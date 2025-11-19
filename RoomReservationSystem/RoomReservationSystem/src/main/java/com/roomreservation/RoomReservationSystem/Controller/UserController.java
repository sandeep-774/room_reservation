package com.roomreservation.RoomReservationSystem.Controller;

import java.security.Principal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.roomreservation.RoomReservationSystem.Entity.Guest;
import com.roomreservation.RoomReservationSystem.Entity.User;
import com.roomreservation.RoomReservationSystem.dao.GuestRepository;
import com.roomreservation.RoomReservationSystem.dao.UserRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    UserRepository  userRepository;

    @Autowired
    GuestRepository guestRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
    // principal.getName() will return the logged-in username (email/username)
    String username = principal.getName();

    // If you want full name, fetch from DB using username
     Optional<User> userOptional = userRepository.findByEmail(username);
     User user = userOptional.get();
    model.addAttribute("name", user.getName());
        return "normal/user_dashboard";
    }


    @GetMapping("/roomReserve")
    public String showReserve(Model model, Principal principal) {
        String username = principal.getName();

        // safer optional handling
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("name", user.getName());
        model.addAttribute("fullName", user.getName());
        model.addAttribute("guest", new Guest());

        return "normal/roomReserve";
    }

    // ✅ Handle reservation submission
    @PostMapping("/reserve")
    public String reserveRoom(@ModelAttribute("guest") @Valid Guest guest,
                              BindingResult result,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model,
                              RedirectAttributes redirectAttributes,Principal principal) {
                                String username = principal.getName();

        // safer optional handling
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("name", user.getName());
        model.addAttribute("fullName", user.getName());
        if (result.hasErrors()) {
            model.addAttribute("title", "Reservation - Error");
            return "normal/roomReserve"; // stay on same page if validation fails
        }

        try {
            // find logged-in user
            User loggedInUser = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // link reservation with user
            guest.setUser(loggedInUser);

            // save reservation
            guestRepository.save(guest);

            // success flash message
            redirectAttributes.addFlashAttribute("success", "Room reserved successfully!");
            return "redirect:/user/dashboard";

        } catch (Exception e) {
            result.reject("error.guest", "Reservation failed. Please try again.");
            model.addAttribute("title", "Reservation - Error");
            return "normal/roomReserve";
        }
    }

    @GetMapping("/viewReservations")
    public String viewReservations(Model model, Principal principal) {
        // Get logged-in user
        String username = principal.getName();
        
         User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        // Fetch reservations of logged-in user
        List<Guest> reservations = guestRepository.findByUserEmail(username);

        model.addAttribute("reservations", reservations);
        model.addAttribute("name", user.getName()); // for sidebar user name
        return "normal/viewReservation"; // maps to viewReservations.html

    }


    // ✅ Show Update Form
@GetMapping("/editReservation/{id}")
public String showEditReservation(@PathVariable("id") int id,
                                  Model model,
                                  Principal principal) {
    // logged-in user
    String email = principal.getName();
    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    // fetch reservation
    Guest reservation = guestRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reservation not found"));

    // check if reservation belongs to logged-in user
 if (!Objects.equals(reservation.getUser().getId(), user.getId())) {
    throw new RuntimeException("Unauthorized access");
}

    model.addAttribute("guest", reservation);
    model.addAttribute("name", user.getName());
    return "normal/editReservation"; // editReservation.html
}

// ✅ Handle Update Submission
@PostMapping("/updateReservation/{id}")
public String updateReservation(@PathVariable("id") int id,
                                @ModelAttribute("guest") @Valid Guest guest,
                                BindingResult result,
                                Principal principal,
                                RedirectAttributes redirectAttributes,
                                Model model) {
    String email = principal.getName();
    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    if (result.hasErrors()) {
        model.addAttribute("name", user.getName());
        return "normal/editReservation"; // stay on form with errors
    }

    Guest existingReservation = guestRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reservation not found"));

    if (!Objects.equals(existingReservation.getUser().getId(), user.getId())) {
        throw new RuntimeException("Unauthorized access");
    }

    // ✅ update only allowed fields
    existingReservation.setName(guest.getName());
    existingReservation.setAadhar(guest.getAadhar());
    existingReservation.setContact(guest.getContact());
    existingReservation.setWork(guest.getWork());
    existingReservation.setRoomNo(guest.getRoomNo());
    existingReservation.setDate(guest.getDate());
    existingReservation.setDescription(guest.getDescription());

    guestRepository.save(existingReservation);

    redirectAttributes.addFlashAttribute("success", "Reservation updated successfully!");
    return "redirect:/user/viewReservations";
}

// ✅ Delete Reservation
@GetMapping("/deleteReservation/{id}")
public String deleteReservation(@PathVariable("id") int id,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
    String email = principal.getName();
    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    Guest reservation = guestRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reservation not found"));

    // ensure logged-in user owns this reservation
    if (!Objects.equals(reservation.getUser().getId(), user.getId())) {
        throw new RuntimeException("Unauthorized access");
    }

    guestRepository.delete(reservation);

    redirectAttributes.addFlashAttribute("success", "Reservation deleted successfully!");
    return "redirect:/user/viewReservations";
}


// Show search form for update
@GetMapping("/searchReservation")
public String showSearchForm(Model model, Principal principal) {
    String email = principal.getName();
    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    model.addAttribute("name", user.getName());
    return "normal/searchReservation"; // search form page
}

// Handle search form submission
@PostMapping("/searchReservation")
public String searchReservation(@RequestParam("aadhar") String aadhar,
                                @RequestParam("contact") String contact,
                                Principal principal,
                                Model model) {
    String email = principal.getName();
    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    // Fetch reservations by user + aadhar + contact
    List<Guest> reservations = guestRepository.findByUserEmailAndAadharAndContact(email, aadhar, contact);

    model.addAttribute("reservations", reservations);
    model.addAttribute("name", user.getName());

    return "normal/viewReservation"; // reuse same view page
}

}

