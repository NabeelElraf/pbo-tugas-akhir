package com.Restoran.backend.Repository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CrudRepository <T> {
    List<T> findAll() throws SQLException;

    Optional<T> findById(int id) throws SQLException;

    void insert(T data) throws SQLException;

    int update(T data) throws SQLException;

    int delete(int id) throws SQLException;
}
