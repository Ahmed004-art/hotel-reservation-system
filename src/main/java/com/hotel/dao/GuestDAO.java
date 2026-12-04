package com.hotel.dao;

import com.hotel.model.Guest;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class GuestDAO extends AbstractDAO<Guest> {

    private static final String SELECT =
            "SELECT id, full_name, phone, email, id_number, nationality, gender FROM guests ";

    @Override
    protected Guest map(ResultSet rs) throws SQLException {
        return new Guest(rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"),
                rs.getString("email"), rs.getString("id_number"), rs.getString("nationality"),
                rs.getString("gender"));
    }

    @Override
    public List<Guest> findAll() throws SQLException {
        return query(SELECT + "ORDER BY full_name");
    }

    @Override
    public List<Guest> search(String keyword) throws SQLException {
        return query(SELECT + "WHERE full_name ILIKE ? OR phone ILIKE ? OR email ILIKE ? OR id_number ILIKE ? "
                + "OR nationality ILIKE ? ORDER BY full_name", like(keyword, 5));
    }

    @Override
    public int insert(Guest g) throws SQLException {
        return executeInsert(
                "INSERT INTO guests (full_name, phone, email, id_number, nationality, gender) VALUES (?,?,?,?,?,?)",
                g.getFullName(), g.getPhone(), g.getEmail(), g.getIdNumber(), g.getNationality(), g.getGender());
    }

    @Override
    public boolean update(Guest g) throws SQLException {
        return execute(
                "UPDATE guests SET full_name=?, phone=?, email=?, id_number=?, nationality=?, gender=? WHERE id=?",
                g.getFullName(), g.getPhone(), g.getEmail(), g.getIdNumber(), g.getNationality(), g.getGender(),
                g.getId()) > 0;
    }

    @Override
    public boolean delete(int id) throws SQLException {
        return execute("DELETE FROM guests WHERE id=?", id) > 0;
    }

    public int countAll() throws SQLException {
        return (int) scalar("SELECT COUNT(*) FROM guests");
    }
}
