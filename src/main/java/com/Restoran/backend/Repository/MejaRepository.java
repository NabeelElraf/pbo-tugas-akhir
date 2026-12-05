package com.Restoran.backend.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.Restoran.backend.Model.Meja;

public class MejaRepository extends BaseRepository<Meja> {

    private static final String SELECT =
            "SELECT id, nomor, kapasitas, tipe, biaya_dasar FROM meja";

    @Override
    protected Meja mapRow(ResultSet rs) throws SQLException {
        return new Meja(rs.getInt("id"), rs.getString("nomor"), rs.getInt("kapasitas"),
                rs.getString("tipe"), rs.getDouble("biaya_dasar"));
    }

    @Override
    public List<Meja> findAll() throws SQLException {
        return queryList(SELECT + " ORDER BY id", null);
    }

    @Override
    public Optional<Meja> findById(int id) throws SQLException {
        return queryOne(SELECT + " WHERE id = ?", s -> s.setInt(1, id));
    }

    public Optional<Meja> findByNomor(String nomor) throws SQLException {
        return queryOne(SELECT + " WHERE nomor = ?", s -> s.setString(1, nomor));
    }

    public List<Meja> findByTipe(String tipe) throws SQLException {
        return queryList(SELECT + " WHERE tipe = ? ORDER BY id", s -> s.setString(1, tipe));
    }

    @Override
    public void insert(Meja data) throws SQLException {
        executeUpdate("INSERT INTO meja (nomor, kapasitas, tipe, biaya_dasar) VALUES (?, ?, ?, ?)", s -> {
            s.setString(1, data.getNomor());
            s.setInt(2, data.getKapasitas());
            s.setString(3, data.getTipe());
            s.setDouble(4, data.getBiayaDasar());
        });
    }

    @Override
    public int update(Meja data) throws SQLException {
        return executeUpdate("UPDATE meja SET nomor = ?, kapasitas = ?, tipe = ?, biaya_dasar = ? WHERE id = ?", s -> {
            s.setString(1, data.getNomor());
            s.setInt(2, data.getKapasitas());
            s.setString(3, data.getTipe());
            s.setDouble(4, data.getBiayaDasar());
            s.setInt(5, data.getId());
        });
    }

    @Override
    public int delete(int id) throws SQLException {
        return executeUpdate("DELETE FROM meja WHERE id = ?", s -> s.setInt(1, id));
    }
}
