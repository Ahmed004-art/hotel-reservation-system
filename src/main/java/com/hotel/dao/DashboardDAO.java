package com.hotel.dao;

import com.hotel.db.DBConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Read-only statistics for the dashboard. All totals come back in ONE query
 * so the dashboard loads quickly even over a slow internet connection.
 */
public class DashboardDAO {

    /** Immutable bundle of dashboard numbers. */
    public record Stats(int totalRooms, int availableRooms, int occupiedRooms, int maintenanceRooms,
                        int guests, int activeBookings, double revenue) {

        public double occupancyRate() {
            return totalRooms == 0 ? 0 : (double) occupiedRooms / totalRooms;
        }
    }

    public Stats loadStats() throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM rooms), "
                + "(SELECT COUNT(*) FROM rooms WHERE status='AVAILABLE'), "
                + "(SELECT COUNT(*) FROM rooms WHERE status='OCCUPIED'), "
                + "(SELECT COUNT(*) FROM rooms WHERE status='MAINTENANCE'), "
                + "(SELECT COUNT(*) FROM guests), "
                + "(SELECT COUNT(*) FROM bookings WHERE status IN ('BOOKED','CHECKED_IN')), "
                + "(SELECT COALESCE(SUM(total),0) FROM bookings WHERE status <> 'CANCELLED')";
        return DBConnection.withRetry(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Stats(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4),
                        rs.getInt(5), rs.getInt(6), rs.getDouble(7));
            }
        });
    }

    /** Revenue per room type (excluding cancelled bookings), highest first. */
    public Map<String, Double> revenueByRoomType() throws SQLException {
        String sql = "SELECT r.room_type, COALESCE(SUM(b.total),0) AS revenue FROM rooms r "
                + "LEFT JOIN bookings b ON b.room_id = r.id AND b.status <> 'CANCELLED' "
                + "GROUP BY r.room_type ORDER BY revenue DESC";
        return DBConnection.withRetry(c -> {
            Map<String, Double> map = new LinkedHashMap<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString(1), rs.getDouble(2));
                }
            }
            return map;
        });
    }
}
