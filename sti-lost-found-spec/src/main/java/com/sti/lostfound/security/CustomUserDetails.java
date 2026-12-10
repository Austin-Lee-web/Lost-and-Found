package com.sti.lostfound.security;

import com.sti.lostfound.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

/**
 * Wraps our User so Spring Security can use it for login and role checks.
 * Controllers get the real User back with getUser(), so they can call getDashboardUrl() and the rest.
 */
public class CustomUserDetails implements UserDetails {

    private final User user;

    /** Input: the user who logged in. */
    public CustomUserDetails(User user) {
        this.user = user;
    }

    /** Returns the wrapped User (our own model object). */
    public User getUser() {
        return user;
    }

    /** Gives the role as an authority, for example ROLE_STUDENT or ROLE_ADMIN. */
    @Override
    public List<GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    /** The stored password hash. Spring compares it with the typed password. */
    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    /** The login name, which is the email. */
    @Override
    public String getUsername() {
        return user.getEmail();
    }

    /** Inactive accounts cannot log in. */
    @Override
    public boolean isEnabled() {
        return user.isActive();
    }
}
