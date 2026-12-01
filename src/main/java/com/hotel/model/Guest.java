package com.hotel.model;

/** A hotel guest. Extends {@link Person}. */
public class Guest extends Person {

    private String idNumber;
    private String nationality;

    public Guest(int id, String fullName, String phone, String email, String idNumber, String nationality) {
        super(id, fullName, phone, email);
        this.idNumber = idNumber;
        this.nationality = nationality;
    }

    @Override
    public String getRole() {
        return "Guest";
    }

    @Override
    public String getDisplayName() {
        return fullName + " - " + nationality + " guest";
    }

    public String getIdNumber() { return idNumber; }

    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getNationality() { return nationality; }

    public void setNationality(String nationality) { this.nationality = nationality; }

    @Override
    public String toString() {
        return fullName + " (" + phone + ")";
    }
}
