package com.hotel.dao;

import com.hotel.model.Booking;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BookingDAO extends AbstractDAO<Booking> {

    private static final String SELECT =
            "SELECT b.id, b.guest_id, b.room_id, b.check_in, b.check_out, b.total, b.payment_method, b.status, "
                    + "b.breakfast, g.full_name AS guest_name, r.room_number, r.room_type "
                    + "FROM bookings b JOIN guests g ON g.id = b.guest_id JOIN rooms r ON r.id = b.room_id ";

    @Override
    protected Booking map(ResultSet rs) throws SQLException {
        Booking b = new Booking(rs.getInt("id"), rs.getInt("guest_id"), rs.getInt("room_id"),
                rs.getDate("check_in").toLocalDate(), rs.getDate("check_out").toLocalDate(),
                rs.getDouble("total"), rs.getString("payment_method"), rs.getString("status"),
                rs.getBoolean("breakfast"));
        b.setGuestName(rs.getString("guest_name"));
        b.setRoomNumber(rs.getString("room_number"));
        b.setRoomType(rs.getString("room_type"));
        return b;
    }

    @Override
    public List<Booking> findAll() throws SQLException {
        return query(SELECT + "ORDER BY b.check_in DESC, b.id DESC");
    }

    /** Most recently created bookings, for the dashboard. */
    public List<Booking> findRecent(int limit) throws SQLException {
        return query(SELECT + "ORDER BY b.created_at DESC, b.id DESC LIMIT ?", limit);
    }

    @Override
    public List<Booking> search(String keyword) throws SQLException {
        return query(SELECT + "WHERE g.full_name ILIKE ? OR r.room_number ILIKE ? OR b.status ILIKE ? "
                + "OR b.payment_method ILIKE ? ORDER BY b.check_in DESC", like(keyword, 4));
    }

    @Override
    public int insert(Booking b) throws SQLException {
        return executeInsert("INSERT INTO bookings (guest_id, room_id, check_in, check_out, total, payment_method, "
                        + "status, breakfast) VALUES (?,?,?,?,?,?,?,?)",
                b.getGuestId(), b.getRoomId(), java.sql.Date.valueOf(b.getCheckIn()),
                java.sql.Date.valueOf(b.getCheckOut()), b.getTotal(), b.getPaymentMethod(), b.getStatus(),
                b.isBreakfast());
    }

    @Override
    public boolean update(Booking b) throws SQLException {
        return execute("UPDATE bookings SET guest_id=?, room_id=?, check_in=?, check_out=?, total=?, "
                        + "payment_method=?, status=?, breakfast=? WHERE id=?",
                b.getGuestId(), b.getRoomId(), java.sql.Date.valueOf(b.getCheckIn()),
                java.sql.Date.valueOf(b.getCheckOut()), b.getTotal(), b.getPaymentMethod(), b.getStatus(),
                b.isBreakfast(), b.getId()) > 0;
    }

    public void updateStatus(int bookingId, String status) throws SQLException {
        execute("UPDATE bookings SET status=? WHERE id=?", status, bookingId);
    }

    @Override
    public boolean delete(int id) throws SQLException {
        return execute("DELETE FROM bookings WHERE id=?", id) > 0;
    }

    /** True if the room already has an active booking overlapping the given dates. */
    public boolean hasConflict(int roomId, LocalDate checkIn, LocalDate checkOut, int excludeId) throws SQLException {
        return scalar("SELECT COUNT(*) FROM bookings WHERE room_id=? AND id<>? AND status IN ('BOOKED','CHECKED_IN') "
                        + "AND check_in < ? AND check_out > ?",
                roomId, excludeId, java.sql.Date.valueOf(checkOut), java.sql.Date.valueOf(checkIn)) > 0;
    }
}
