package com.Restoran.backend.Service;

import com.Restoran.backend.Model.Pelanggan;
import com.Restoran.backend.Repository.PelangganRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class PelangganService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final PelangganRepository repository;

    public PelangganService(PelangganRepository repository) {
        if (repository == null) throw new IllegalArgumentException("Repository tidak boleh null.");
        this.repository = repository;
    }

    public List<Pelanggan> getAll() throws SQLException { return repository.findAll(); }
    public Optional<Pelanggan> getById(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("ID harus lebih dari 0.");
        return repository.findById(id);
    }

    public void tambah(String nama, String telepon, String email) throws SQLException {
        validasi(nama, telepon, email);
        repository.insert(new Pelanggan(nama.trim(), telepon.trim(), email == null ? null : email.trim()));
    }

    public void ubah(int id, String nama, String telepon, String email) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("ID harus lebih dari 0.");
        validasi(nama, telepon, email);
        int affected = repository.update(new Pelanggan(id, nama.trim(), telepon.trim(), email == null ? null : email.trim(), null));
        if (affected == 0) throw new IllegalArgumentException("Pelanggan tidak ditemukan atau tidak ada perubahan.");
    }

    public void hapus(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("ID harus lebih dari 0.");
        int affected = repository.delete(id);
        if (affected == 0) throw new IllegalArgumentException("Pelanggan tidak ditemukan.");
    }

    private void validasi(String nama, String telepon, String email) {
        if (nama == null || nama.trim().isEmpty() || nama.trim().length() > 80)
            throw new IllegalArgumentException("Nama wajib diisi dan maksimal 80 karakter.");
        if (telepon == null || telepon.trim().isEmpty() || telepon.trim().length() > 20)
            throw new IllegalArgumentException("Telepon wajib diisi dan maksimal 20 karakter.");
        if (email != null && !email.trim().isEmpty()
                && (email.trim().length() > 120 || !EMAIL.matcher(email.trim()).matches()))
            throw new IllegalArgumentException("Email tidak valid atau lebih dari 120 karakter.");
    }
}
