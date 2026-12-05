package com.Restoran.backend.Controller;

import com.Restoran.backend.Model.Meja;
import com.Restoran.backend.Service.MejaService;

import java.util.List;
import java.util.Optional;

public class MejaController {

    private final MejaService service;

    public MejaController() {
        this(new MejaService());
    }

    public MejaController(MejaService service) {
        this.service = service;
    }

    public List<Meja> ambilSemuaMeja() { return service.ambilSemua(); }
    public List<Meja> ambilMejaByTipe(String tipe) { return service.ambilByTipe(tipe); }
    public Optional<Meja> ambilMejaById(int id) { return service.ambilById(id); }
    public List<String> ambilDaftarTipe() { return Meja.DAFTAR_TIPE; }
    public void tambahMeja(Meja meja) { service.tambah(meja); }
    public void ubahMeja(Meja meja) { service.ubah(meja); }
    public void hapusMeja(int id) { service.hapus(id); }
}
