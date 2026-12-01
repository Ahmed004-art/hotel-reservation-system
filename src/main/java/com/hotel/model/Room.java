package com.hotel.model;

/** A hotel room. */
public class Room implements Identifiable {

    public static final String AVAILABLE = "AVAILABLE";
    public static final String OCCUPIED = "OCCUPIED";
    public static final String MAINTENANCE = "MAINTENANCE";

    private int id;
    private String roomNumber;
    private String roomType;
    private double price;
    private String status;
    private boolean hasWifi;
    private boolean hasAc;

    public Room(int id, String roomNumber, String roomType, double price, String status,
                boolean hasWifi, boolean hasAc) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.status = status;
        this.hasWifi = hasWifi;
        this.hasAc = hasAc;
    }

    @Override
    public int getId() { return id; }

    @Override
    public void setId(int id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }

    public String getRoomType() { return roomType; }

    public double getPrice() { return price; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public boolean isHasWifi() { return hasWifi; }

    public boolean isHasAc() { return hasAc; }

    @Override
    public String toString() {
        return String.format("Room %s - %s (SLE %.2f/night)", roomNumber, roomType, price);
    }
}
