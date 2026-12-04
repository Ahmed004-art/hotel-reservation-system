package com.hotel.model;

/** A hotel guest. Extends {@link Person} (INHERITANCE). */
public class Guest extends Person {

    private String idNumber;
    private String nationality;
    private String gender;

    public Guest(int id, String fullName, String phone, String email,
                 String idNumber, String nationality, String gender) {
        super(id, fullName, phone, email);
        this.idNumber = idNumber;
        this.nationality = nationality;
        this.gender = gender;
    }

    /** POLYMORPHISM: every kind of Person describes its own role. */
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

    public String getGender() { return gender; }

    public void setGender(String gender) { this.gender = gender; }

    @Override
    public String toString() {
        return fullName + "  (" + phone + ")";
    }
}
