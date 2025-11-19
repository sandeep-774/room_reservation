package com.roomreservation.RoomReservationSystem.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.roomreservation.RoomReservationSystem.Entity.Guest;

public interface GuestRepository extends JpaRepository<Guest, Integer> {
    List<Guest> findByUserEmail(String email);

    List<Guest> findByUserEmailAndAadharAndContact(String email, String aadhar, String contact);

}
