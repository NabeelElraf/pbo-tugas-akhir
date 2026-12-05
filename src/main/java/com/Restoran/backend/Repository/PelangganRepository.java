package com.Restoran.backend.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import com.Restoran.backend.Model.Pelanggan;

public class PelangganRepository extends BaseRepository<Pelanggan> {
    private static final String KOLOM = "id, nama, telepon, email, dibuat";

    @Override
    protected Pelanggan mapRow(ResultSet rs) throws SQLException {
        Timestamp dibuat = rs.getTimestamp("dibuat");
        return new Pelanggan(rs.getInt("id"), rs.getString("nama"),
                rs.getString("telepon"), rs.getString("email"),
                dibuat == null ? null : dibuat.toLocalDateTime());
    }

    @Override
    public List<Pelanggan> findAll() throws SQLException {
        return queryList("SELECT " + KOLOM + " FROM pelanggan ORDER BY id", null);
    }

    @Override
    public Optional<Pelanggan> findById(int id) throws SQLException {
        return queryOne("SELECT " + KOLOM + " FROM pelanggan WHERE id = ?",
                statement -> statement.setInt(1, id));
    }

    @Override
    public void insert(Pelanggan data) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, telepon, email) VALUES (?, ?, ?)";
        executeUpdate(sql, statement -> {
            statement.setString(1, data.getNama());
            statement.setString(2, data.getTelepon());
            statement.setString(3, data.getEmail());
        });
    }

    @Override
    public int update(Pelanggan data) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, telepon = ?, email = ? WHERE id = ?";
        return executeUpdate(sql, statement -> {
            statement.setString(1, data.getNama());
            statement.setString(2, data.getTelepon());
            statement.setString(3, data.getEmail());
            statement.setInt(4, data.getId());
        });
    }

    @Override
    public int delete(int id) throws SQLException {
        return executeUpdate("DELETE FROM pelanggan WHERE id = ?",
                statement -> statement.setInt(1, id));
    }
}
