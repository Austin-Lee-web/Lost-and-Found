package com.sti.lostfound.repository;

import com.sti.lostfound.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Database access for users. Spring writes the actual SQL for us.
 * OOP: Abstraction - we only describe what we need; Spring provides the code.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Finds a user by email (emails are stored in lowercase). */
    Optional<User> findByEmail(String email);
}
