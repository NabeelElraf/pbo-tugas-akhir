package com.Restoran.backend.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import com.Restoran.backend.Model.Meja;
import com.Restoran.backend.Model.Pelanggan;
import com.Restoran.backend.Model.Reservasi;

public interface ReservasiService {

    List<Reservasi> ambilSemua();

    List<Reservasi> ambilByTanggal(LocalDate tanggal);

    List<Reservasi> cari(String namaPelanggan, LocalDate tanggal);

    Optional<Reservasi> ambilById(int id);

    List<Pelanggan> ambilDaftarPelanggan();

    List<Meja> cariMejaTersedia(LocalDate tanggal, LocalTime jamMulai,
                                int durasiMenit, int jumlahOrang, int reservasiId);

    void tambah(Reservasi reservasi);

    void ubah(Reservasi reservasi);

    void ubahStatus(int id, String status);

    void hapus(int id);

    double hitungBiaya(int mejaId, int jumlahOrang);
}
