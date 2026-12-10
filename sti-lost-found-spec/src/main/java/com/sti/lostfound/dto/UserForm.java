package com.sti.lostfound.dto;

import com.sti.lostfound.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The Add User form on the admin Manage page. Students also need a student number.
 */
public class UserForm {

    @NotNull(message = "Choose a role.")
    private Role role;

    @NotBlank(message = "Full name is required.")
    @Size(max = 100, message = "Full name must be 100 characters or fewer.")
    private String fullName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Enter a valid email address.")
    private String email;

    @NotBlank(message = "A temporary password is required.")
    @Size(min = 8, message = "Password must be at least 8 characters.")
    private String password;

    @Size(max = 30, message = "Student number must be 30 characters or fewer.")
    private String studentNumber;

    /** Returns STUDENT or ADMIN. */
    public Role getRole() { return role; }
    /** Sets the role. */
    public void setRole(Role role) { this.role = role; }
    /** Returns the full name. */
    public String getFullName() { return fullName; }
    /** Sets the full name. */
    public void setFullName(String fullName) { this.fullName = fullName; }
    /** Returns the email. */
    public String getEmail() { return email; }
    /** Sets the email. */
    public void setEmail(String email) { this.email = email; }
    /** Returns the temporary password. */
    public String getPassword() { return password; }
    /** Sets the temporary password. */
    public void setPassword(String password) { this.password = password; }
    /** Returns the student number. */
    public String getStudentNumber() { return studentNumber; }
    /** Sets the student number. */
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
}
