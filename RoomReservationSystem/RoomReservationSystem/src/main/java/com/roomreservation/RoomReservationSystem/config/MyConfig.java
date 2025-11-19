package com.roomreservation.RoomReservationSystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class MyConfig {

    // 1. UserDetailsService bean - FIXED (make sure UserDetailsServiceImp is @Service)
    // 1. UserDetailsService bean - FIXED (make sure UserDetailsServiceImp is @Service)
    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsServiceImp();
    }

    // 2. Password encoder bean - CORRECT
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 3. Authentication provider - CORRECT
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // 4. Security filter chain - FIXED (several issues)
   @Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/", "/signup", "/signin","/aboutus","/contact", "/css/**", "/js/**", "/images/**").permitAll() // allow public
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/user/**").hasRole("USER")
            .anyRequest().authenticated()
        )
        .formLogin(form -> form
            .loginPage("/signin")
            .loginProcessingUrl("/dologin")
            .defaultSuccessUrl("/user/dashboard", true)
            .failureUrl("/signin?error=true")
            .usernameParameter("email")   // 👈 matches your field
            .passwordParameter("password")
        )
        .authenticationProvider(authenticationProvider())
        .logout(logout -> logout
            .logoutUrl("/logout")  // URL to trigger logout
            .logoutSuccessUrl("/") // Redirect after logout
            .permitAll()
        )
        .csrf(csrf -> csrf.disable()); // ⚠️ disables CSRF (only if you’re testing!)
        
    return http.build();
}

}