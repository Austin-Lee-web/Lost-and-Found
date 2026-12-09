package com.sti.lostandfound.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * A student who can report items, browse, and submit claims.
 * INHERITANCE: extends User and adds the student number.
 * POLYMORPHISM: overrides the role-specific methods of User.
 */
@Entity
@DiscriminatorValue("STUDENT")
public class Student extends User {

    @Column(unique = true, length = 20)
    private String studentNumber;

    /** Required by JPA. */
    protected Student() {
    }

    public Student(String fullName, String email, String passwordHash, String studentNumber) {
        super(fullName, email, passwordHash);
        setStudentNumber(studentNumber);
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(String studentNumber) {
        this.studentNumber = FieldValidator.requireText(studentNumber, "Student number", 20);
    }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }

    @Override
    public String getDashboardPath() {
        return "/student/dashboard";
    }

    @Override
    public String getPermissionSummary() {
        return "Report items, browse found and lost items, and submit claims.";
    }
}
