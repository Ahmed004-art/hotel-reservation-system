package com.hotel.dao;

import com.hotel.model.Staff;
import com.hotel.util.Security;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class StaffDAO extends AbstractDAO<Staff> {

    private static final String SELECT = "SELECT id, full_name, phone, email, username, role FROM staff ";

    @Override
    protected Staff map(ResultSet rs) throws SQLException {
        return new Staff(rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"),
                rs.getString("email"), rs.getString("username"), rs.getString("role"));
    }

    /** @return the matching staff member, or null if the credentials are wrong */
    public Staff authenticate(String username, char[] password) throws SQLException {
        List<Staff> result = query(SELECT + "WHERE username=? AND password_hash=?",
                username, Security.sha256(password));
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<Staff> findAll() throws SQLException {
        return query(SELECT + "ORDER BY full_name");
    }

    @Override
    public List<Staff> search(String keyword) throws SQLException {
        return query(SELECT + "WHERE full_name ILIKE ? OR username ILIKE ? OR role ILIKE ?", like(keyword, 3));
    }

    /** Inserts with a default password equal to the username (must be changed). */
    @Override
    public int insert(Staff s) throws SQLException {
        return executeInsert("INSERT INTO staff (full_name, phone, email, username, password_hash, role) VALUES (?,?,?,?,?,?)",
                s.getFullName(), s.getPhone(), s.getEmail(), s.getUsername(),
                Security.sha256(s.getUsername().toCharArray()), s.getRole());
    }

    @Override
    public boolean update(Staff s) throws SQLException {
        return execute("UPDATE staff SET full_name=?, phone=?, email=?, username=?, role=? WHERE id=?",
                s.getFullName(), s.getPhone(), s.getEmail(), s.getUsername(), s.getRole(), s.getId()) > 0;
    }

    @Override
    public boolean delete(int id) throws SQLException {
        return execute("DELETE FROM staff WHERE id=?", id) > 0;
    }
}
