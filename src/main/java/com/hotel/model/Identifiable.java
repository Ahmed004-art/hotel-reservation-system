package com.hotel.model;

/** Any entity stored in the database with an integer primary key. */
public interface Identifiable {
    int getId();

    void setId(int id);
}
