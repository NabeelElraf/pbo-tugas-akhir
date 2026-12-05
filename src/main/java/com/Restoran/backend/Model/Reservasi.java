package com.Restoran.backend.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class Reservasi {

    public static final List<String> DAFTAR_STATUS =
            List.of("Baru", "Dikonfirmasi", "Selesai", "Batal");

    private int id;
    private String kodeBooking;
    private int pelangganId;
    private int mejaId;
    private LocalDate tanggal;
    private LocalTime jamMulai;
    private int durasiMenit = 120;
    private int jumlahOrang;
    private String status = "Baru";
    private double biayaLayanan;
    private String catatan = "";
    private LocalDateTime dibuat;
    private LocalDateTime diubah;

    private String namaPelanggan;
    private String nomorMeja;

    public Reservasi() {}

    public Reservasi(int pelangganId, int mejaId, LocalDate tanggal, LocalTime jamMulai,
                     int durasiMenit, int jumlahOrang, String catatan) {
        this.pelangganId = pelangganId;
        this.mejaId = mejaId;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.durasiMenit = durasiMenit;
        this.jumlahOrang = jumlahOrang;
        this.catatan = catatan == null ? "" : catatan;
    }

    public LocalTime getJamSelesai() {
        return jamMulai == null ? null : jamMulai.plusMinutes(durasiMenit);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKodeBooking() { return kodeBooking; }
    public void setKodeBooking(String kodeBooking) { this.kodeBooking = kodeBooking; }

    public int getPelangganId() { return pelangganId; }
    public void setPelangganId(int pelangganId) { this.pelangganId = pelangganId; }

    public int getMejaId() { return mejaId; }
    public void setMejaId(int mejaId) { this.mejaId = mejaId; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public LocalTime getJamMulai() { return jamMulai; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }

    public int getDurasiMenit() { return durasiMenit; }
    public void setDurasiMenit(int durasiMenit) { this.durasiMenit = durasiMenit; }

    public int getJumlahOrang() { return jumlahOrang; }
    public void setJumlahOrang(int jumlahOrang) { this.jumlahOrang = jumlahOrang; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getBiayaLayanan() { return biayaLayanan; }
    public void setBiayaLayanan(double biayaLayanan) { this.biayaLayanan = biayaLayanan; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan == null ? "" : catatan; }

    public LocalDateTime getDibuat() { return dibuat; }
    public void setDibuat(LocalDateTime dibuat) { this.dibuat = dibuat; }

    public LocalDateTime getDiubah() { return diubah; }
    public void setDiubah(LocalDateTime diubah) { this.diubah = diubah; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNomorMeja() { return nomorMeja; }
    public void setNomorMeja(String nomorMeja) { this.nomorMeja = nomorMeja; }
}
