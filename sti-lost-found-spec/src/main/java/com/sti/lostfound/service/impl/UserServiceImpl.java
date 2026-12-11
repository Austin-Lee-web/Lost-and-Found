package com.sti.lostfound.service.impl;

import com.sti.lostfound.model.ActivityType;
import com.sti.lostfound.model.Admin;
import com.sti.lostfound.model.Student;
import com.sti.lostfound.model.User;
import com.sti.lostfound.repository.ClaimRepository;
import com.sti.lostfound.repository.ItemRepository;
import com.sti.lostfound.repository.UserRepository;
import com.sti.lostfound.service.ActivityLogService;
import com.sti.lostfound.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * OOP: Abstraction in use - implements the UserService contract.
 * Creates, edits, activates, and deletes accounts. Passwords are hashed before saving.
 */
@Service
public class UserServiceImpl implements UserService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLog;

    /** Constructor injection: Spring provides every dependency. */
    public UserServiceImpl(UserRepository userRepository, ItemRepository itemRepository,
                           ClaimRepository claimRepository, PasswordEncoder passwordEncoder,
                           ActivityLogService activityLog) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityLog = activityLog;
    }

    /** Returns all users for the User Management table. */
    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /** Finds a user by email, ignoring capital letters. Result: the user, or empty. */
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * Creates a student. The Student constructor checks the name, email, and number first,
     * then the email must not already exist.
     */
    @Override
    @Transactional
    public Student createStudent(String fullName, String email, String rawPassword,
                                 String studentNumber, User actor) {
        Student student = new Student(fullName, email, encodePassword(rawPassword), studentNumber); // OOP: Inheritance
        ensureEmailFree(student.getEmail(), null);
        Student saved = userRepository.save(student);
        activityLog.log(ActivityType.USER_CREATED, "Created student account " + saved.getEmail(), actor);
        return saved;
    }

    /** Creates an admin account, with the same checks as a student. */
    @Override
    @Transactional
    public Admin createAdmin(String fullName, String email, String rawPassword, User actor) {
        Admin admin = new Admin(fullName, email, encodePassword(rawPassword));
        ensureEmailFree(admin.getEmail(), null);
        Admin saved = userRepository.save(admin);
        activityLog.log(ActivityType.USER_CREATED, "Created admin account " + saved.getEmail(), actor);
        return saved;
    }

    /** Changes a user's name and email. The setters check each value; the email must stay unique. */
    @Override
    @Transactional
    public User updateProfile(Long userId, String fullName, String email, User actor) {
        User user = getOrThrow(userId);
        user.setFullName(fullName);
        user.setEmail(email);
        ensureEmailFree(user.getEmail(), user.getId());
        User saved = userRepository.save(user);
        activityLog.log(ActivityType.USER_UPDATED, "Updated account " + saved.getEmail(), actor);
        return saved;
    }

    /**
     * Turns an account on or off. You cannot deactivate your own account,
     * so the admin cannot lock themselves out.
     */
    @Override
    @Transactional
    public void setActive(Long userId, boolean active, User actor) {
        User user = getOrThrow(userId);
        if (active) {
            user.activate();
        } else {
            if (actor != null && userId.equals(actor.getId())) {
                throw new IllegalStateException("You cannot deactivate your own account.");
            }
            user.deactivate();
        }
        userRepository.save(user);
        activityLog.log(ActivityType.USER_ACTIVE_CHANGED,
                (active ? "Activated " : "Deactivated ") + user.getEmail(), actor);
    }

    /**
     * Deletes an account, but only when it has no reports or claims.
     * Accounts with history must be deactivated instead, so the records stay correct.
     */
    @Override
    @Transactional
    public void deleteUser(Long userId, User actor) {
        User user = getOrThrow(userId);
        if (actor != null && userId.equals(actor.getId())) {
            throw new IllegalStateException("You cannot delete your own account.");
        }
        boolean hasReports = itemRepository.existsByReporter(user);
        boolean hasClaims = claimRepository.existsByClaimant(user);   // students and admins can both have claims
        if (hasReports || hasClaims) {
            throw new IllegalStateException(
                    "This account has reports or claims, so it cannot be deleted. Deactivate it instead.");
        }
        String email = user.getEmail();
        userRepository.delete(user);
        activityLog.log(ActivityType.USER_DELETED, "Deleted account " + email, actor);
    }

    /**
     * Hashes a raw password after checking its length.
     * Input: the password typed in the form. Result: the BCrypt hash to store.
     */
    private String encodePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
        return passwordEncoder.encode(rawPassword);   // BCrypt: a one-way scramble, cannot be reversed
    }

    /**
     * Checks that no other account uses this email.
     * Inputs: the email, and the id of the account being edited (null when creating a new one).
     */
    private void ensureEmailFree(String email, Long ownId) {
        Optional<User> existing = userRepository.findByEmail(email);
        if (existing.isPresent() && !existing.get().getId().equals(ownId)) {
            throw new IllegalStateException("That email is already used by another account.");
        }
    }

    /** Finds a user by id, or throws a clear message if it does not exist. */
    private User getOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("That user could not be found."));
    }
}
