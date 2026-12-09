package com.sti.lostandfound.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * An administrator who manages items, claims, users, and history.
 * INHERITANCE: extends User.
 * POLYMORPHISM: overrides the role-specific methods of User.
 */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    /** Required by JPA. */
    protected Admin() {
    }

    public Admin(String fullName, String email, String passwordHash) {
        super(fullName, email, passwordHash);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public String getDashboardPath() {
        return "/admin/dashboard";
    }

    @Override
    public String getPermissionSummary() {
        return "Manage items, review claims, manage users, and view history.";
    }
}
