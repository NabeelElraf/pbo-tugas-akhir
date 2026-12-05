package com.Restoran.backend.Service;

import com.Restoran.backend.Model.Reservasi;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservasiService {

    List<Reservasi> ambilSemua();

    List<Reservasi> ambilByTanggal(LocalDate tanggal);

    Optional<Reservasi> ambilById(int id);


    void tambah(Reservasi reservasi);

    void ubah(Reservasi reservasi);

    void ubahStatus(int id, String status);

    void hapus(int id);
    
    double hitungBiaya(int mejaId, int jumlahOrang);
}
