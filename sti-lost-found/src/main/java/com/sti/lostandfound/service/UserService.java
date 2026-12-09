package com.sti.lostandfound.service;

import com.sti.lostandfound.model.Role;
import com.sti.lostandfound.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Operations on user accounts (students and admins).
 * ABSTRACTION: controllers depend on this interface, not on the implementation class.
 */
public interface UserService {

    List<User> findAll();

    /** Users whose name or email contains the keyword, optionally limited to one role. */
    List<User> search(String keyword, Role role);

    Optional<User> findById(Long userId);

    Optional<User> findByEmail(String email);

    /**
     * Creates a student or admin account. The password is checked and hashed before saving.
     * The student number is required for students and ignored for admins.
     */
    User createUser(Role role, String fullName, String email, String studentNumber,
                    String rawPassword, User actor);

    /** Updates the name, email, and (for students) the student number. */
    User updateUser(Long userId, String fullName, String email, String studentNumber, User actor);

    /** Replaces the password with a new hashed one. */
    void changePassword(Long userId, String newRawPassword, User actor);

    /** Turns an account on or off. Inactive accounts cannot log in. */
    void setActive(Long userId, boolean active, User actor);

    /** Deletes an account only when it has no reports, claims, or activity history. */
    void deleteUser(Long userId, User actor);

    long countAll();
}
