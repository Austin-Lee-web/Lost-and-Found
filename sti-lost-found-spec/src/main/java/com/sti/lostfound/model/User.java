package com.sti.lostfound.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.util.List;

/**
 * OOP: Abstraction and Inheritance - User is an ABSTRACT class.
 * You cannot create a plain User. You create a Student or an Admin, and each one
 * extends (inherits from) this class.
 * The table stores both kinds of user; the "user_type" column tells them apart
 * (JPA single-table inheritance).
 */
// OOP CONCEPT: ABSTRACTION
// WHERE: User.java (abstract class), and ClaimService.java / ItemService.java (interfaces)
// CONNECTION: Student and Admin extend User. Controllers talk to the service interfaces,
// not to the implementation classes.
// EXPLANATION: We only say WHAT a user or a service can do. The detail (how the claim is
// saved, how the role is checked) is hidden inside the class that does the work.
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type")
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // OOP: Encapsulation - the fields are private. Setters check the input before saving it.
    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // We store a BCrypt hash, never the plain password.
    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean active = true;

    /** No-argument constructor required by JPA. Protected so normal code cannot use it. */
    protected User() {
    }

    /**
     * Constructor with checks. Every subclass calls this one first.
     * Inputs: full name, email, and the already-hashed password.
     */
    protected User(String fullName, String email, String passwordHash) {
        setFullName(fullName);
        setEmail(email);
        setPasswordHash(passwordHash);
    }

    // OOP: Polymorphism - each subclass answers these questions in its own way.

    /** Returns the role of this user, STUDENT or ADMIN. */
    public abstract Role getRole();

    /** Returns the page this user lands on after login. */
    public abstract String getDashboardUrl();

    /** Returns the sidebar links this user sees. */
    public abstract List<MenuLink> getMenuLinks();

    /** Returns the database id, or null if the user has not been saved yet. */
    public Long getId() {
        return id;
    }

    /** Returns the full name. */
    public String getFullName() {
        return fullName;
    }

    /**
     * Sets the full name. Input must not be blank and at most 100 characters.
     * Throws IllegalArgumentException with a message the form can show.
     */
    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (fullName.trim().length() > 100) {
            throw new IllegalArgumentException("Full name must be 100 characters or fewer.");
        }
        this.fullName = fullName.trim();
    }

    /** Returns the email, always in lowercase. */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email. Input must look like name@domain.com.
     * The email is stored in lowercase so "Ana@STI.edu" and "ana@sti.edu" are the same.
     */
    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Enter a valid email address, for example name@sti.edu.");
        }
        this.email = email.trim().toLowerCase();
    }

    /** Returns the stored password hash. */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** Sets the password hash. Input must not be blank. */
    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("A password is required.");
        }
        this.passwordHash = passwordHash;
    }

    /** Returns true if the account can log in. */
    public boolean isActive() {
        return active;
    }

    /** Deactivates the account. The user can no longer log in, but their records stay. */
    public void deactivate() {
        this.active = false;
    }

    /** Reactivates the account so the user can log in again. */
    public void activate() {
        this.active = true;
    }
}
