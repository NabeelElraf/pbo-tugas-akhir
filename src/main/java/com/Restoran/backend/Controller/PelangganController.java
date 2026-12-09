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
    }//Constructor yang menerima Service. Jika service bernilai null, constructor melempar IllegalArgumentException.

    public List<Pelanggan> getAll() throws SQLException { return service.getAll(); }//Meneruskan permintaan untuk mengambil semua pelanggan ke service.getAll().
    public Optional<Pelanggan> getById(int id) throws SQLException { return service.getById(id); }//Meneruskan permintaan pencarian berdasarkan ID ke service.getById(id).
    public void tambah(String nama, String telepon, String email) throws SQLException {
        service.tambah(nama, telepon, email);
    }//Meneruskan data pelanggan baru ke service.tambah(...).
    public void ubah(int id, String nama, String telepon, String email) throws SQLException {
        service.ubah(id, nama, telepon, email);
    }//Meneruskan ID dan data baru ke service.ubah(...).
    public void hapus(int id) throws SQLException { service.hapus(id); }
}//Meneruskan permintaan penghapusan ke service.hapus(id).
