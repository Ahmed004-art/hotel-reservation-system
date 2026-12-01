package com.hotel.dao;

import com.hotel.model.Identifiable;

import java.sql.SQLException;
import java.util.List;

/** Common CRUD contract for every table. New modules just implement this interface. */
public interface GenericDAO<T extends Identifiable> {

    List<T> findAll() throws SQLException;

    List<T> search(String keyword) throws SQLException;

    /** @return the generated primary key */
    int insert(T item) throws SQLException;

    boolean update(T item) throws SQLException;

    boolean delete(int id) throws SQLException;
}
