package com.sti.lostandfound.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Abstract parent class for every system user.
 *
 * OOP concepts shown here:
 *  - ENCAPSULATION: fields are private and changed only through validated setters.
 *  - INHERITANCE:   Student and Admin extend this class and reuse its shared attributes.
 *  - POLYMORPHISM:  the abstract methods below are implemented differently by each subclass.
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    /** Stores a BCrypt hash. Plaintext passwords are never saved or displayed. */
    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Required by JPA. */
    protected User() {
    }

    protected User(String fullName, String email, String passwordHash) {
        setFullName(fullName);
        setEmail(email);
        setPasswordHash(passwordHash);
    }

    // ---------- Polymorphic behaviour: each subclass answers in its own way ----------

    /** The role of this user. */
    public abstract Role getRole();

    /** The page this user lands on after logging in. */
    public abstract String getDashboardPath();

    /** A short description of what this user is allowed to do. */
    public abstract String getPermissionSummary();

    // ---------- Encapsulated attributes ----------

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = FieldValidator.requireText(fullName, "Full name", 100);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = FieldValidator.requireEmail(email);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }
        this.passwordHash = passwordHash;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
