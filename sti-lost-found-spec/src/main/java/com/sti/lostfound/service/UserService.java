package com.sti.lostfound.service;

import com.sti.lostfound.model.Admin;
import com.sti.lostfound.model.Student;
import com.sti.lostfound.model.User;

import java.util.List;
import java.util.Optional;

/**
 * OOP: Abstraction - the rules for managing users, without the details of how they are stored.
 * The admin User Management page calls these methods.
 */
public interface UserService {

    /** Returns every user, for the User Management table. */
    List<User> findAll();

    /** Finds a user by email. Result: the user, or empty if no account has that email. */
    Optional<User> findByEmail(String email);

    /** Creates a student account. The raw password is hashed before it is saved. */
    Student createStudent(String fullName, String email, String rawPassword, String studentNumber, User actor);

    /** Creates an admin account. The raw password is hashed before it is saved. */
    Admin createAdmin(String fullName, String email, String rawPassword, User actor);

    /** Changes a user's name and email. Input: the user id and the new values. */
    User updateProfile(Long userId, String fullName, String email, User actor);

    /** Turns an account on or off. An inactive user cannot log in. */
    void setActive(Long userId, boolean active, User actor);

    /** Deletes a user, but only if they have no reports or claims. Use deactivation otherwise. */
    void deleteUser(Long userId, User actor);
}
