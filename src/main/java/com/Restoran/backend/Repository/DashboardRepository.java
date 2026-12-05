package com.Restoran.backend.Repository;

import com.Restoran.backend.DatabaseConnection;
import com.Restoran.backend.Model.DashboardRingkasan;
import com.Restoran.backend.Model.Reservasi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pembacaan agregat untuk dashboard.
 *
 * <p>Tidak extends {@link BaseRepository} karena isinya bukan CRUD satu tabel:
 * semua angka dihitung di database lewat {@code COUNT}, {@code SUM}, dan
 * {@code GROUP BY}, sehingga tidak ada baris yang perlu di-{@code mapRow}.
 *
 * <p>Modul ini hanya membaca tabel milik modul lain, tidak pernah menulis.
 */
public class DashboardRepository {

    /** Semua angka tunggal diambil dalam satu perjalanan ke database. */
    private static final String SQL_RINGKASAN =
            "SELECT "
            + " (SELECT COUNT(*) FROM pelanggan) AS total_pelanggan,"
            + " (SELECT COUNT(*) FROM meja) AS total_meja,"
            + " (SELECT COUNT(*) FROM reservasi) AS total_reservasi,"
            + " (SELECT COUNT(*) FROM reservasi WHERE tanggal = ?) AS reservasi_hari_ini,"
            + " (SELECT COUNT(*) FROM meja m WHERE NOT EXISTS ("
            + "     SELECT 1 FROM reservasi r"
            + "     WHERE r.meja_id = m.id AND r.tanggal = ? AND r.status <> 'Batal'"
            + " )) AS meja_tersedia,"
            + " (SELECT COALESCE(SUM(biaya_layanan), 0) FROM reservasi"
            + "     WHERE status <> 'Batal') AS total_biaya";

    private static final String SQL_PER_STATUS =
            "SELECT status, COUNT(*) AS jumlah FROM reservasi GROUP BY status";

    private static final String SQL_HARI_INI =
            "SELECT r.kode_booking, p.nama AS nama_pelanggan, m.nomor AS nomor_meja,"
            + " r.jam_mulai, r.durasi_menit, r.status"
            + " FROM reservasi r"
            + " JOIN pelanggan p ON p.id = r.pelanggan_id"
            + " JOIN meja m ON m.id = r.meja_id"
            + " WHERE r.tanggal = ?"
            + " ORDER BY r.jam_mulai, r.id"
            + " LIMIT 5";

    public DashboardRingkasan muat() throws SQLException {
        LocalDate hariIni = LocalDate.now();
        DashboardRingkasan ringkasan = new DashboardRingkasan();

        try (Connection connection = DatabaseConnection.getConnection()) {
            bacaAngka(connection, hariIni, ringkasan);
            bacaPerStatus(connection, ringkasan);
            bacaReservasiHariIni(connection, hariIni, ringkasan);
        }

        ringkasan.setDimuat(LocalDateTime.now());
        return ringkasan;
    }

    private void bacaAngka(Connection connection, LocalDate hariIni,
                           DashboardRingkasan ringkasan) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_RINGKASAN)) {
            statement.setDate(1, Date.valueOf(hariIni));
            statement.setDate(2, Date.valueOf(hariIni));
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    ringkasan.setTotalPelanggan(rs.getInt("total_pelanggan"));
                    ringkasan.setTotalMeja(rs.getInt("total_meja"));
                    ringkasan.setTotalReservasi(rs.getInt("total_reservasi"));
                    ringkasan.setJumlahReservasiHariIni(rs.getInt("reservasi_hari_ini"));
                    ringkasan.setMejaTersediaHariIni(rs.getInt("meja_tersedia"));
                    ringkasan.setTotalBiayaLayanan(rs.getDouble("total_biaya"));
                }
            }
        }
    }

    /**
     * Status yang belum punya reservasi tetap ditampilkan dengan angka 0,
     * supaya urutan dan jumlah baris di dashboard tidak berubah-ubah.
     */
    private void bacaPerStatus(Connection connection, DashboardRingkasan ringkasan)
            throws SQLException {
        Map<String, Integer> hasil = new LinkedHashMap<>();
        for (String status : Reservasi.DAFTAR_STATUS) {
            hasil.put(status, 0);
        }

        try (PreparedStatement statement = connection.prepareStatement(SQL_PER_STATUS);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                hasil.put(rs.getString("status"), rs.getInt("jumlah"));
            }
        }

        ringkasan.setJumlahPerStatus(hasil);
    }

    private void bacaReservasiHariIni(Connection connection, LocalDate hariIni,
                                      DashboardRingkasan ringkasan) throws SQLException {
        List<DashboardRingkasan.BarisReservasi> baris = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(SQL_HARI_INI)) {
            statement.setDate(1, Date.valueOf(hariIni));
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Time jam = rs.getTime("jam_mulai");
                    baris.add(new DashboardRingkasan.BarisReservasi(
                            rs.getString("kode_booking"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("nomor_meja"),
                            jam == null ? null : jam.toLocalTime(),
                            rs.getInt("durasi_menit"),
                            rs.getString("status")));
                }
            }
        }

        ringkasan.setReservasiHariIni(baris);
    }
}
