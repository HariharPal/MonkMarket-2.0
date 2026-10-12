package com.drunkncode.identity_service.entity.helper;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CustomUserDetails implements UserDetails {


    private UUID userId;

    private String email;

    private String passwordHash;

    private Set<GrantedAuthority> authorities;
//
//    private boolean enabled;
//
//    private boolean accountNonLocked;


    public CustomUserDetails(UUID userId, String email, String passwordHash, Set<GrantedAuthority> authorities){
        this.userId = userId;
        this.email = email;
        this.passwordHash= passwordHash;
        this.authorities = authorities;
    }

    public UUID getUserId() {
        return userId;
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return passwordHash;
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
        return true;
    }
}
