package com.hotel.model;

/**
 * Abstract base class for every person in the system (INHERITANCE).
 * Subclasses must define {@link #getRole()} and may override {@link #getDisplayName()}
 * (POLYMORPHISM).
 */
public abstract class Person implements Identifiable {

    protected int id;
    protected String fullName;
    protected String phone;
    protected String email;

    protected Person(int id, String fullName, String phone, String email) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    /** Each kind of person describes its own role. */
    public abstract String getRole();

    /** Default display text; subclasses override to customise. */
    public String getDisplayName() {
        return fullName + " (" + getRole() + ")";
    }

    @Override
    public int getId() { return id; }

    @Override
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }

    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }

    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return fullName;
    }
}
