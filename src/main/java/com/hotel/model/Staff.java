package com.hotel.model;

/** A staff member who can log in. Extends {@link Person}. */
public class Staff extends Person {

    private String username;
    private String role;

    public Staff(int id, String fullName, String phone, String email, String username, String role) {
        super(id, fullName, phone, email);
        this.username = username;
        this.role = role;
    }

    @Override
    public String getRole() {
        return role;
    }

    @Override
    public String getDisplayName() {
        return fullName + " [" + role + " - @" + username + "]";
    }

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }

    public void setRole(String role) { this.role = role; }
}
