package com.Restoran.backend.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.Restoran.backend.DatabaseConnection;

public abstract class BaseRepository<T> implements CrudRepository<T> {

    @FunctionalInterface
    protected interface Binder {

        void bind(PreparedStatement statement) throws SQLException;
    }

    protected abstract T mapRow(ResultSet resultSet) throws SQLException;

    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    protected List<T> queryList(String sql, Binder binder)
            throws SQLException {

        // Menampung seluruh objek hasil query.
        List<T> results = new ArrayList<>();

        // Try-with-resources menutup Connection dan
        // PreparedStatement secara otomatis setelah selesai.
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Mengisi parameter (?) jika Binder tersedia.
            if (binder != null) {
                binder.bind(statement);
            }

            // Menjalankan SELECT dan mendapatkan hasilnya.
            try (ResultSet resultSet = statement.executeQuery()) {

                // Membaca setiap baris hasil query.
                while (resultSet.next()) {

                    // Mengubah baris database menjadi objek Java.
                    results.add(mapRow(resultSet));
                }
            }
        }

        return results;
    }

    protected Optional<T> queryOne(String sql, Binder binder)
            throws SQLException {

        // Membuka koneksi dan menyiapkan perintah SQL.
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Mengisi parameter (?) apabila diperlukan.
            if (binder != null) {
                binder.bind(statement);
            }

            // Menjalankan SELECT.
            try (ResultSet resultSet = statement.executeQuery()) {

                // Memeriksa apakah terdapat hasil query.
                if (resultSet.next()) {

                    // Mengubah hasil menjadi objek Java
                    // dan membungkusnya menggunakan Optional.
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        // Apabila tidak ada data yang ditemukan.
        return Optional.empty();
    }

    protected int executeUpdate(String sql, Binder binder)
            throws SQLException {

        // Membuka koneksi dan menyiapkan perintah SQL.
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Mengisi parameter (?) apabila diperlukan.
            if (binder != null) {
                binder.bind(statement);
            }

            // Menjalankan INSERT, UPDATE, atau DELETE.
            // Mengembalikan jumlah baris yang terpengaruh.
            return statement.executeUpdate();
        }
    }
}