package com.roomreservation.RoomReservationSystem.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "Guest")
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "gid")
    private int id;

    @NotBlank(message = "Name is mandatory")
    private String name;

    @NotBlank(message = "Aadhar number is mandatory")
    @Size(min = 12, max = 12, message = "Aadhar number must be 12 digits")
    private String aadhar;

    @NotBlank(message = "Contact is mandatory")
    @Size(min = 10, max = 10, message = "Contact number must be 10 digits")
    private String contact;

    @NotBlank(message = "Work field is mandatory")
    private String work;

    @NotBlank(message = "Room number is mandatory")
    private String roomNo;

    private String description;

    private String date;

    @ManyToOne
    @JoinColumn(name = "user_id") // foreign key in Guest table
    private User user;

    public Guest() {}

    public Guest(int id, String name, String aadhar, String contact, String work,
                 String roomNo, String description, String date, User user) {
        this.id = id;
        this.name = name;
        this.aadhar = aadhar;
        this.contact = contact;
        this.work = work;
        this.roomNo = roomNo;
        this.description = description;
        this.date = date;
        this.user = user;
    }

    // getters and setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAadhar() {
        return aadhar;
    }

    public void setAadhar(String aadhar) {
        this.aadhar = aadhar;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getWork() {
        return work;
    }

    public void setWork(String work) {
        this.work = work;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public String toString() {
        return "Guest [id=" + id + ", name=" + name + ", aadhar=" + aadhar +
               ", contact=" + contact + ", work=" + work + ", roomNo=" + roomNo +
               ", description=" + description + ", date=" + date + ", user=" + user + "]";
    }
}
