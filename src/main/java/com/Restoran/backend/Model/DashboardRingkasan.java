package com.Restoran.backend.Model;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Hasil satu kali pembacaan dashboard.
 *
 * <p>Bukan tabel di database: seluruh isinya dihitung lewat query agregat
 * ({@code COUNT}, {@code SUM}, {@code GROUP BY}) sehingga tidak perlu memuat
 * seluruh baris ke memori.
 */
public class DashboardRingkasan {

    private int totalPelanggan;
    private int totalMeja;
    private int totalReservasi;
    private int jumlahReservasiHariIni;
    private int mejaTersediaHariIni;
    private double totalBiayaLayanan;
    private Map<String, Integer> jumlahPerStatus = new LinkedHashMap<>();
    private List<BarisReservasi> reservasiHariIni = new ArrayList<>();
    private LocalDateTime dimuat = LocalDateTime.now();

    public int getTotalPelanggan() { return totalPelanggan; }
    public void setTotalPelanggan(int totalPelanggan) { this.totalPelanggan = totalPelanggan; }

    public int getTotalMeja() { return totalMeja; }
    public void setTotalMeja(int totalMeja) { this.totalMeja = totalMeja; }

    public int getTotalReservasi() { return totalReservasi; }
    public void setTotalReservasi(int totalReservasi) { this.totalReservasi = totalReservasi; }

    public int getJumlahReservasiHariIni() { return jumlahReservasiHariIni; }
    public void setJumlahReservasiHariIni(int jumlahReservasiHariIni) {
        this.jumlahReservasiHariIni = jumlahReservasiHariIni;
    }

    public int getMejaTersediaHariIni() { return mejaTersediaHariIni; }
    public void setMejaTersediaHariIni(int mejaTersediaHariIni) {
        this.mejaTersediaHariIni = mejaTersediaHariIni;
    }

    public double getTotalBiayaLayanan() { return totalBiayaLayanan; }
    public void setTotalBiayaLayanan(double totalBiayaLayanan) {
        this.totalBiayaLayanan = totalBiayaLayanan;
    }

    public Map<String, Integer> getJumlahPerStatus() { return jumlahPerStatus; }
    public void setJumlahPerStatus(Map<String, Integer> jumlahPerStatus) {
        this.jumlahPerStatus = jumlahPerStatus;
    }

    public List<BarisReservasi> getReservasiHariIni() { return reservasiHariIni; }
    public void setReservasiHariIni(List<BarisReservasi> reservasiHariIni) {
        this.reservasiHariIni = reservasiHariIni;
    }

    public LocalDateTime getDimuat() { return dimuat; }
    public void setDimuat(LocalDateTime dimuat) { this.dimuat = dimuat; }

    /** Satu baris tabel "Reservasi hari ini". */
    public static class BarisReservasi {

        private final String kodeBooking;
        private final String namaPelanggan;
        private final String nomorMeja;
        private final LocalTime jamMulai;
        private final int durasiMenit;
        private final String status;

        public BarisReservasi(String kodeBooking, String namaPelanggan, String nomorMeja,
                              LocalTime jamMulai, int durasiMenit, String status) {
            this.kodeBooking = kodeBooking;
            this.namaPelanggan = namaPelanggan;
            this.nomorMeja = nomorMeja;
            this.jamMulai = jamMulai;
            this.durasiMenit = durasiMenit;
            this.status = status;
        }

        public String getKodeBooking() { return kodeBooking; }
        public String getNamaPelanggan() { return namaPelanggan; }
        public String getNomorMeja() { return nomorMeja; }
        public LocalTime getJamMulai() { return jamMulai; }
        public int getDurasiMenit() { return durasiMenit; }
        public String getStatus() { return status; }

        public LocalTime getJamSelesai() {
            return jamMulai == null ? null : jamMulai.plusMinutes(durasiMenit);
        }
    }
}
