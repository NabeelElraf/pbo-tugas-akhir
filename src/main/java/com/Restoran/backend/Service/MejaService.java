package com.Restoran.backend.Service;

import com.Restoran.backend.Model.Meja;
import com.Restoran.backend.Repository.MejaRepository;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

/**
 * IllegalArgumentException = kesalahan yang bisa diperbaiki pengguna (validasi, duplikat, FK).
 * IllegalStateException = kegagalan teknis database.
 */
public class MejaService {

    private static final String TIDAK_DITEMUKAN = "Data meja tidak ditemukan. Silakan refresh data.";
    private final MejaRepository repository;

    public MejaService() {
        this(new MejaRepository());
    }

    public MejaService(MejaRepository repository) {
        this.repository = repository;
    }

    public List<Meja> ambilSemua() {
        try {
            return repository.findAll();
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    public List<Meja> ambilByTipe(String tipe) {
        if (!tipeValid(tipe)) {
            throw new IllegalArgumentException(pesanTipe());
        }
        try {
            return repository.findByTipe(tipe);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    public Optional<Meja> ambilById(int id) {
        try {
            return repository.findById(id);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    public void tambah(Meja meja) {
        validasi(meja);
        meja.setNomor(meja.getNomor().trim());
        try {
            if (repository.findByNomor(meja.getNomor()).isPresent()) {
                throw new IllegalArgumentException(pesanDuplikat(meja.getNomor()));
            }
            repository.insert(meja);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    public void ubah(Meja meja) {
        validasi(meja);
        meja.setNomor(meja.getNomor().trim());
        try {
            if (repository.findById(meja.getId()).isEmpty()) {
                throw new IllegalArgumentException(TIDAK_DITEMUKAN);
            }
            Optional<Meja> pemilik = repository.findByNomor(meja.getNomor());
            if (pemilik.isPresent() && pemilik.get().getId() != meja.getId()) {
                throw new IllegalArgumentException(pesanDuplikat(meja.getNomor()));
            }
            repository.update(meja);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    public void hapus(int id) {
        try {
            if (repository.findById(id).isEmpty()) {
                throw new IllegalArgumentException(TIDAK_DITEMUKAN);
            }
            repository.delete(id);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    private void validasi(Meja m) {
        if (m.getNomor() == null || m.getNomor().trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor meja wajib diisi.");
        }
        if (m.getKapasitas() <= 0) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");
        }
        if (!tipeValid(m.getTipe())) {
            throw new IllegalArgumentException(pesanTipe());
        }
        if (Double.isNaN(m.getBiayaDasar()) || Double.isInfinite(m.getBiayaDasar())) {
            throw new IllegalArgumentException("Biaya dasar harus berupa angka yang valid.");
        }
        if (m.getBiayaDasar() < 0) {
            throw new IllegalArgumentException("Biaya dasar tidak boleh negatif.");
        }
    }

    private boolean tipeValid(String tipe) {
        return tipe != null && Meja.DAFTAR_TIPE.contains(tipe);
    }

    private String pesanTipe() {
        return "Tipe meja harus salah satu dari: " + String.join(", ", Meja.DAFTAR_TIPE) + ".";
    }

    private String pesanDuplikat(String nomor) {
        return "Nomor meja \"" + nomor + "\" sudah digunakan. Gunakan nomor lain.";
    }

    private RuntimeException terjemahkan(SQLException e) {
        int kode = e.getErrorCode();
        if (kode == 1062) {
            return new IllegalArgumentException("Nomor meja sudah digunakan. Gunakan nomor lain.");
        }
        if (kode == 1451 || e instanceof SQLIntegrityConstraintViolationException) {
            return new IllegalArgumentException("Meja tidak dapat dihapus karena masih memiliki "
                    + "riwayat reservasi. Selesaikan atau hapus reservasi terkait terlebih dahulu.");
        }
        return new IllegalStateException("Terjadi kesalahan pada database: " + e.getMessage(), e);
    }
}
