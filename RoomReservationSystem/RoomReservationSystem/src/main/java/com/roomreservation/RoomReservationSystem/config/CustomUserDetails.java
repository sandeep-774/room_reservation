package com.roomreservation.RoomReservationSystem.config;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.roomreservation.RoomReservationSystem.Entity.User;

public class CustomUserDetails implements UserDetails { // Fixed spelling

    private User user; // Use User directly, not Optional
    
    public CustomUserDetails(User user) { // Accept User object
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        SimpleGrantedAuthority simpleGrantedAuthority = new SimpleGrantedAuthority(user.getRole());
        return List.of(simpleGrantedAuthority);
    }

    @Override
    public String getPassword() {
       return user.getPassword();
    }

    @Override
    public String getUsername() {
       return user.getEmail();
    }

    // You MUST implement these methods too:
    @Override
    public boolean isAccountNonExpired() {
        return true; // Add your logic if needed
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Add your logic if needed
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Add your logic if needed
    }

    @Override
    public boolean isEnabled() {
        return user.isActive(); // Use your user's active status
    }
    
    // Optional: Get the actual user entity
    public User getUser() {
        return user;
    }
}