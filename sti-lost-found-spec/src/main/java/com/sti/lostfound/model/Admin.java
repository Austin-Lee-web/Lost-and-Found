package com.sti.lostfound.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.List;

/**
 * OOP: Inheritance - Admin extends User.
 * An admin reviews claims, manages items and users, and views the history.
 */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    /** No-argument constructor required by JPA. */
    protected Admin() {
    }

    /**
     * Creates an admin. Inputs: name, email, and hashed password.
     * super(...) runs the User constructor, which does the shared checks.
     */
    public Admin(String fullName, String email, String passwordHash) {
        super(fullName, email, passwordHash);   // OOP: Inheritance - call the parent constructor
    }

    /** OOP: Polymorphism - admins always have the ADMIN role. */
    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    /** OOP: Polymorphism - after login, admins land on the admin dashboard. */
    @Override
    public String getDashboardUrl() {
        return "/admin/dashboard";
    }

    /** OOP: Polymorphism - the admin menu, with 4 links (limit is 5). */
    @Override
    public List<MenuLink> getMenuLinks() {
        return List.of(
                new MenuLink("Dashboard", "/admin/dashboard"),
                new MenuLink("Report an Item", "/student/report"),   // admins can report lost or found items too
                new MenuLink("Manage", "/admin/manage"),
                new MenuLink("History", "/admin/history"));
    }
}
