package com.sti.lostandfound.service.impl;

import com.sti.lostandfound.exception.ResourceNotFoundException;
import com.sti.lostandfound.model.ActivityType;
import com.sti.lostandfound.model.Admin;
import com.sti.lostandfound.model.Role;
import com.sti.lostandfound.model.Student;
import com.sti.lostandfound.model.User;
import com.sti.lostandfound.repository.ActivityLogRepository;
import com.sti.lostandfound.repository.ClaimRepository;
import com.sti.lostandfound.repository.ItemRepository;
import com.sti.lostandfound.repository.UserRepository;
import com.sti.lostandfound.service.ActivityLogService;
import com.sti.lostandfound.service.UserService;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of UserService. Holds the business rules for user accounts.
 */
@Service
public class UserServiceImpl implements UserService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final ActivityLogRepository activityLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    public UserServiceImpl(UserRepository userRepository, ItemRepository itemRepository,
                           ClaimRepository claimRepository, ActivityLogRepository activityLogRepository,
                           PasswordEncoder passwordEncoder, ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.activityLogRepository = activityLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll(Sort.by("fullName"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> search(String keyword, Role role) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return userRepository.findAll(Sort.by("fullName")).stream()
                .filter(user -> role == null || user.getRole() == role)
                .filter(user -> needle.isEmpty()
                        || user.getFullName().toLowerCase(Locale.ROOT).contains(needle)
                        || user.getEmail().contains(needle))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email == null ? "" : email.trim());
    }

    @Override
    @Transactional
    public User createUser(Role role, String fullName, String email, String studentNumber,
                           String rawPassword, User actor) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        validatePassword(rawPassword);

        // The constructors validate the name, email, and student number.
        User user = (role == Role.STUDENT)
                ? new Student(fullName, email, passwordEncoder.encode(rawPassword), studentNumber)
                : new Admin(fullName, email, passwordEncoder.encode(rawPassword));

        if (userRepository.existsByEmailIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        if (user instanceof Student student
                && userRepository.studentNumberExists(student.getStudentNumber())) {
            throw new IllegalArgumentException("This student number is already registered.");
        }

        User saved = userRepository.save(user);
        activityLogService.log(ActivityType.USER_CREATED,
                "Created " + role.getLabel() + " account for " + saved.getFullName(), actor);
        return saved;
    }

    @Override
    @Transactional
    public User updateUser(Long userId, String fullName, String email, String studentNumber, User actor) {
        User user = getOrThrow(userId);

        // Duplicate checks run before any setter changes the entity.
        String newEmail = email == null ? "" : email.trim();
        if (!newEmail.isEmpty() && !newEmail.equalsIgnoreCase(user.getEmail())
                && userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new IllegalArgumentException("Another account already uses this email.");
        }
        if (user instanceof Student student) {
            String newNumber = studentNumber == null ? "" : studentNumber.trim();
            if (!newNumber.isEmpty() && !newNumber.equals(student.getStudentNumber())
                    && userRepository.studentNumberExists(newNumber)) {
                throw new IllegalArgumentException("This student number is already registered.");
            }
            student.setStudentNumber(studentNumber);
        }

        user.setFullName(fullName);
        user.setEmail(email);
        activityLogService.log(ActivityType.USER_UPDATED,
                "Updated account of " + user.getFullName(), actor);
        return user;
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String newRawPassword, User actor) {
        User user = getOrThrow(userId);
        validatePassword(newRawPassword);
        user.setPasswordHash(passwordEncoder.encode(newRawPassword));
        activityLogService.log(ActivityType.USER_UPDATED,
                "Changed password of " + user.getFullName(), actor);
    }

    @Override
    @Transactional
    public void setActive(Long userId, boolean active, User actor) {
        User user = getOrThrow(userId);
        if (!active && isSameUser(actor, userId)) {
            throw new IllegalStateException("You cannot deactivate your own account.");
        }
        user.setActive(active);
        activityLogService.log(ActivityType.USER_STATUS_CHANGED,
                (active ? "Activated" : "Deactivated") + " account of " + user.getFullName(), actor);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId, User actor) {
        if (isSameUser(actor, userId)) {
            throw new IllegalStateException("You cannot delete your own account.");
        }
        User user = getOrThrow(userId);

        boolean hasReports = itemRepository.countByReporter(user) > 0;
        boolean hasClaims = user instanceof Student student && claimRepository.countByClaimant(student) > 0;
        boolean hasActivity = activityLogRepository.countByActor(user) > 0;
        if (hasReports || hasClaims || hasActivity) {
            throw new IllegalStateException(
                    "This account has reports, claims, or activity history. Deactivate it instead.");
        }

        String name = user.getFullName();
        userRepository.delete(user);
        activityLogService.log(ActivityType.USER_DELETED, "Deleted account of " + name, actor);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return userRepository.count();
    }

    // ---------- Private helpers ----------

    private User getOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    private boolean isSameUser(User actor, Long userId) {
        return actor != null && actor.getId() != null && actor.getId().equals(userId);
    }
}
