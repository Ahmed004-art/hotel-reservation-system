package com.hotel.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A room reservation made by a guest. */
public class Booking implements Identifiable {

    public static final String BOOKED = "BOOKED";
    public static final String CHECKED_IN = "CHECKED_IN";
    public static final String CHECKED_OUT = "CHECKED_OUT";
    public static final String CANCELLED = "CANCELLED";

    /** Breakfast price per night, in Leones. */
    public static final double BREAKFAST_PER_NIGHT = 50.0;

    private int id;
    private int guestId;
    private int roomId;
    private String guestName;   // filled from JOIN, for display
    private String roomNumber;  // filled from JOIN, for display
    private String roomType;    // filled from JOIN, for display
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double total;
    private String paymentMethod;
    private String status;
    private boolean breakfast;

    public Booking(int id, int guestId, int roomId, LocalDate checkIn, LocalDate checkOut,
                   double total, String paymentMethod, String status, boolean breakfast) {
        this.id = id;
        this.guestId = guestId;
        this.roomId = roomId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.breakfast = breakfast;
    }

    /** Price calculation shared by the form preview and the saved booking. */
    public static double calculateTotal(double pricePerNight, long nights, boolean breakfast) {
        return nights * (pricePerNight + (breakfast ? BREAKFAST_PER_NIGHT : 0));
    }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    @Override
    public int getId() { return id; }

    @Override
    public void setId(int id) { this.id = id; }

    public int getGuestId() { return guestId; }

    public int getRoomId() { return roomId; }

    public String getGuestName() { return guestName; }

    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getRoomNumber() { return roomNumber; }

    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getRoomType() { return roomType; }

    public void setRoomType(String roomType) { this.roomType = roomType; }

    public LocalDate getCheckIn() { return checkIn; }

    public LocalDate getCheckOut() { return checkOut; }

    public double getTotal() { return total; }

    public String getPaymentMethod() { return paymentMethod; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public boolean isBreakfast() { return breakfast; }
}
