package com.roomreservation.RoomReservationSystem.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.roomreservation.RoomReservationSystem.Entity.User;
import com.roomreservation.RoomReservationSystem.dao.UserRepository;

@Service
public class UserDetailsServiceImp implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        
        // fetch user from database
        User user = userRepository.findByEmail(username) // This should return Optional<User>
                .orElseThrow(() -> new UsernameNotFoundException("Could not find user with email: " + username));

        return new CustomUserDetails(user); // Pass the User object, not Optional
    }
}