package com.roomreservation.RoomReservationSystem.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.roomreservation.RoomReservationSystem.Entity.User;
import com.roomreservation.RoomReservationSystem.dao.UserRepository;

import jakarta.validation.Valid;

@Controller
public class HomeController {
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String homePage(Model model) {
        model.addAttribute("title", "Home - Room Reservation System");
        model.addAttribute("user", new User());
        return "home";
    }

    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("title", "Signup");
        return "signup";
    }

   @PostMapping("/signup")
public String saveUser(@ModelAttribute("user") @Valid User user, 
                      BindingResult result, 
                      Model model) {
    if(result.hasErrors()) {
        model.addAttribute("title", "Signup - Error");
        return "signup";
    }

    if(userRepository.existsByEmail(user.getEmail())) {
        result.rejectValue("email", "error.user", "Email already exists");
        model.addAttribute("title", "Signup - Error");
        return "signup";
    }

    try {
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        user.setRole("ROLE_USER");
        user.setActive(true);

        // save user in DB
        userRepository.save(user);

        // ✅ Redirect with message
        return "redirect:/signin?success=true";

    } catch (Exception e) {
        result.reject("error.user", "Registration failed. Please try again.");
        model.addAttribute("title", "Signup - Error");
        return "signup";
    }
}

    
    @GetMapping("/signin")
    public String showLoginForm(Model model) {
        model.addAttribute("title", "Login");
        return "login";
    }

    @GetMapping("/aboutus")
    public String aboutUs(Model model) {
        model.addAttribute("title", "About-us");
        return "about";
    }

    @GetMapping("/contact")
    public String contactUs(Model model) {
    model.addAttribute("title", "Contact-us");
    return "contact";
}

}