package com.alumni.system.security;

import com.alumni.system.entity.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Adapts our {@link User} entity to Spring Security's {@link UserDetails}
 * contract. The role is exposed as a single GrantedAuthority prefixed with
 * "ROLE_" (e.g. "ROLE_ADMIN") so that {@code hasRole("ADMIN")} checks in
 * security config and method-level annotations work as expected.
 */
@Getter
public class UserPrincipal implements UserDetails {

    private final Long userId;
    private final String email;

    @JsonIgnore
    private final String password;

    private final String fullName;
    private final String roleName;
    private final boolean active;
    private final boolean emailVerified;

    public UserPrincipal(User user) {
        this.userId = user.getUserId();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.fullName = user.getFirstName() + " " + user.getLastName();
        this.roleName = user.getRole().getRoleName().name();
        this.active = Boolean.TRUE.equals(user.getIsActive());
        this.emailVerified = Boolean.TRUE.equals(user.getIsEmailVerified());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + roleName));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
