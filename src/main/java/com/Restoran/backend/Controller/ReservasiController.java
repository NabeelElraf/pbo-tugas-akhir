package com.Restoran.backend.Controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import com.Restoran.backend.Model.Meja;
import com.Restoran.backend.Model.Pelanggan;
import com.Restoran.backend.Model.Reservasi;
import com.Restoran.backend.Service.ReservasiService;
import com.Restoran.backend.Service.ReservasiServiceImpl;

public class ReservasiController {

    private final ReservasiService service;

    public ReservasiController() {
        this(new ReservasiServiceImpl());
    }

    public ReservasiController(ReservasiService service) {
        if (service == null) {
            throw new IllegalArgumentException("Service tidak boleh null.");
        }
        this.service = service;
    }

    public List<Reservasi> ambilSemua() {
        return service.ambilSemua();
    }

    public List<Reservasi> cari(String namaPelanggan, LocalDate tanggal) {
        return service.cari(namaPelanggan, tanggal);
    }

    public Optional<Reservasi> ambilById(int id) {
        return service.ambilById(id);
    }

    public List<Pelanggan> ambilDaftarPelanggan() {
        return service.ambilDaftarPelanggan();
    }

    public List<Meja> cariMejaTersedia(LocalDate tanggal, LocalTime jamMulai,
                                      int durasiMenit, int jumlahOrang,
                                      int reservasiId) {
        return service.cariMejaTersedia(tanggal, jamMulai,
                durasiMenit, jumlahOrang, reservasiId);
    }

    public void tambah(Reservasi reservasi) {
        service.tambah(reservasi);
    }

    public void ubah(Reservasi reservasi) {
        service.ubah(reservasi);
    }

    public void batalkan(int id) {
        service.ubahStatus(id, "Batal");
    }
}
