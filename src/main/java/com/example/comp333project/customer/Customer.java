package com.example.comp333project.customer;

import com.example.comp333project.PasswordUtil;

import java.time.LocalDate;

public class Customer {
    private int id;
    private String firstName;
    private String secondName;
    private String password;
    private String email;
    private LocalDate registrationDate;
    public Customer() {}
    //hello here


    public Customer(String firstName, String secondName, String email, String password) {
        this.firstName = firstName;
        this.secondName = secondName;
        this.email = email;
        setPassword(password);

    }

    public Customer(int id, String firstName, String secondName,String password, String email, LocalDate registrationDate) {
        this.id = id;
        this.firstName = firstName;
        this.secondName = secondName;
        this.password = password;
        this.email = email;
        this.registrationDate = registrationDate;


    }
    public String getPassword() { return password; }
    public void setPassword(String password) {
        this.password = PasswordUtil.hash(password);
    }
    public void setHashedPassword(String hashedPassword) {
        this.password = hashedPassword;
    }
    public int getId() { return id; }
    public void setId(int Id) { this.id = Id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getSecondName() { return secondName; }
    public void setSecondName(String secondName) { this.secondName = secondName; }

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
