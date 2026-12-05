package com.Restoran.backend.Controller;

import com.Restoran.backend.Model.Pelanggan;
import com.Restoran.backend.Service.PelangganService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PelangganController {
    private final PelangganService service;

    public PelangganController(PelangganService service) {
        if (service == null) throw new IllegalArgumentException("Service tidak boleh null.");
        this.service = service;
    }

    public List<Pelanggan> getAll() throws SQLException { return service.getAll(); }
    public Optional<Pelanggan> getById(int id) throws SQLException { return service.getById(id); }
    public void tambah(String nama, String telepon, String email) throws SQLException {
        service.tambah(nama, telepon, email);
    }
    public void ubah(int id, String nama, String telepon, String email) throws SQLException {
        service.ubah(id, nama, telepon, email);
    }
    public void hapus(int id) throws SQLException { service.hapus(id); }
}
