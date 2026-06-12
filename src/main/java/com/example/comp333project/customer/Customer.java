package com.example.comp333project.customer;

import java.time.LocalDate;

public class Customer {
    private int id;
    private String firstName;
    private String secondName;
    private String password;
    private String phoneNumber;
    private String email;
    private LocalDate registrationDate;
    public Customer() {}
    //hello here


    public Customer(String firstName, String secondName, String password, String phoneNumber, String email) {
        this.firstName = firstName;
        this.secondName = secondName;
        setPassword(password);
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    public Customer(int id, String firstName, String secondName, String password, String phoneNumber, String email, LocalDate registrationDate) {
        this.id = id;
        this.firstName = firstName;
        this.secondName = secondName;
        setPassword(password);
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.registrationDate = registrationDate;
    }

    public int getId() { return id; }
    public void setId(int Id) { this.id = Id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getSecondName() { return secondName; }
    public void setSecondName(String secondName) { this.secondName = secondName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password;  } //here we will need an encryption algo

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }

    public String getFullName() {
        return firstName + " " + secondName;
    }

    @Override
    //hi
    public String toString() {
        return firstName + " " + secondName;
    }
}
