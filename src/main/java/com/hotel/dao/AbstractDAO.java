package com.hotel.dao;

import com.hotel.db.DBConnection;
import com.hotel.model.Identifiable;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Shared JDBC plumbing (INHERITANCE). Every concrete DAO inherits these helpers and only
 * overrides {@link #map(ResultSet)} plus its own SQL (POLYMORPHISM).
 * All queries use PreparedStatement, which prevents SQL injection.
 */
public abstract class AbstractDAO<T extends Identifiable> implements GenericDAO<T> {

    /** Convert the current ResultSet row into a model object. */
    protected abstract T map(ResultSet rs) throws SQLException;

    protected List<T> query(String sql, Object... params) throws SQLException {
        return DBConnection.withRetry(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    List<T> list = new ArrayList<>();
                    while (rs.next()) {
                        list.add(map(rs));
                    }
                    return list;
                }
            }
        });
    }

    protected int executeInsert(String sql, Object... params) throws SQLException {
        return DBConnection.withRetry(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bind(ps, params);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    return keys.next() ? keys.getInt("id") : 0;
                }
            }
        });
    }

    protected int execute(String sql, Object... params) throws SQLException {
        return DBConnection.withRetry(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, params);
                return ps.executeUpdate();
            }
        });
    }

    protected double scalar(String sql, Object... params) throws SQLException {
        return DBConnection.withRetry(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getDouble(1) : 0;
                }
            }
        });
    }

    /** Returns {@code count} copies of "%keyword%" for ILIKE searches across several columns. */
    protected static Object[] like(String keyword, int count) {
        Object[] values = new Object[count];
        Arrays.fill(values, "%" + keyword + "%");
        return values;
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
