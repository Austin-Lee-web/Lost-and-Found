package com.sti.lostfound.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.List;

/**
 * OOP: Inheritance - Student extends User.
 * A student reports items, browses items, claims found items, and tracks their own activity.
 */
@Entity
@DiscriminatorValue("STUDENT")
public class Student extends User {

    // Only students have a student number. The column allows empty values for admins.
    @Column(unique = true, length = 30)
    private String studentNumber;

    /** No-argument constructor required by JPA. */
    protected Student() {
    }

    /**
     * Creates a student. Inputs: name, email, hashed password, and student number.
     * super(...) runs the User constructor first, which does the shared checks.
     */
    public Student(String fullName, String email, String passwordHash, String studentNumber) {
        super(fullName, email, passwordHash);   // OOP: Inheritance - call the parent constructor
        setStudentNumber(studentNumber);
    }

    /** Returns the student number, for example 2024-00101. */
    public String getStudentNumber() {
        return studentNumber;
    }

    /** Sets the student number. Input must not be blank and at most 30 characters. */
    public void setStudentNumber(String studentNumber) {
        if (studentNumber == null || studentNumber.isBlank()) {
            throw new IllegalArgumentException("Student number is required.");
        }
        if (studentNumber.trim().length() > 30) {
            throw new IllegalArgumentException("Student number must be 30 characters or fewer.");
        }
        this.studentNumber = studentNumber.trim();
    }

    /** OOP: Polymorphism - students always have the STUDENT role. */
    @Override
    public Role getRole() {
        return Role.STUDENT;
    }

    /** OOP: Polymorphism - after login, students go to their own dashboard. */
    @Override
    public String getDashboardUrl() {
        return "/student/dashboard";
    }

    /**
     * OOP: Polymorphism - the student menu. Limited to 5 links by the rules.
     * Logout is a button in the top bar, so it is not counted here.
     */
    @Override
    public List<MenuLink> getMenuLinks() {
        return List.of(
                new MenuLink("Dashboard", "/student/dashboard"),
                new MenuLink("Report an Item", "/student/report"),
                new MenuLink("Browse Items", "/student/browse"),
                new MenuLink("My Activity", "/student/activity"));
    }
}
