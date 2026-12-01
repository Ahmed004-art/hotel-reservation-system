package com.hotel.dao;

import com.hotel.model.Room;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class RoomDAO extends AbstractDAO<Room> {

    private static final String SELECT =
            "SELECT id, room_number, room_type, price, status, has_wifi, has_ac FROM rooms ";

    @Override
    protected Room map(ResultSet rs) throws SQLException {
        return new Room(rs.getInt("id"), rs.getString("room_number"), rs.getString("room_type"),
                rs.getDouble("price"), rs.getString("status"),
                rs.getBoolean("has_wifi"), rs.getBoolean("has_ac"));
    }

    @Override
    public List<Room> findAll() throws SQLException {
        return query(SELECT + "ORDER BY room_number");
    }

    public List<Room> findAvailable() throws SQLException {
        return query(SELECT + "WHERE status = ? ORDER BY room_number", Room.AVAILABLE);
    }

    @Override
    public List<Room> search(String keyword) throws SQLException {
        return query(SELECT + "WHERE room_number ILIKE ? OR room_type ILIKE ? OR status ILIKE ? ORDER BY room_number",
                like(keyword, 3));
    }

    @Override
    public int insert(Room r) throws SQLException {
        return executeInsert(
                "INSERT INTO rooms (room_number, room_type, price, status, has_wifi, has_ac) VALUES (?,?,?,?,?,?)",
                r.getRoomNumber(), r.getRoomType(), r.getPrice(), r.getStatus(), r.isHasWifi(), r.isHasAc());
    }

    @Override
    public boolean update(Room r) throws SQLException {
        return execute(
                "UPDATE rooms SET room_number=?, room_type=?, price=?, status=?, has_wifi=?, has_ac=? WHERE id=?",
                r.getRoomNumber(), r.getRoomType(), r.getPrice(), r.getStatus(), r.isHasWifi(), r.isHasAc(),
                r.getId()) > 0;
    }

    public void updateStatus(int roomId, String status) throws SQLException {
        execute("UPDATE rooms SET status=? WHERE id=?", status, roomId);
    }

    @Override
    public boolean delete(int id) throws SQLException {
        return execute("DELETE FROM rooms WHERE id=?", id) > 0;
    }

    public int countByStatus(String status) throws SQLException {
        return (int) scalar("SELECT COUNT(*) FROM rooms WHERE status=?", status);
    }

    public int countAll() throws SQLException {
        return (int) scalar("SELECT COUNT(*) FROM rooms");
    }
}
