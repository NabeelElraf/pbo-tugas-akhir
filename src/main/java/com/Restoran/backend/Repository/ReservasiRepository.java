package com.Restoran.backend.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.Restoran.backend.Model.Meja;
import com.Restoran.backend.Model.Reservasi;

/** Repository khusus query tabel reservasi dan query meja yang tersedia. */
public class ReservasiRepository extends BaseRepository<Reservasi> {

    private static final String SELECT_JOIN =
            "SELECT r.id, r.kode_booking, r.pelanggan_id, r.meja_id, r.tanggal, "
            + "r.jam_mulai, r.durasi_menit, r.jumlah_orang, r.status, "
            + "r.biaya_layanan, r.catatan, r.dibuat, r.diubah, "
            + "p.nama AS nama_pelanggan, m.nomor AS nomor_meja "
            + "FROM reservasi r "
            + "JOIN pelanggan p ON p.id = r.pelanggan_id "
            + "JOIN meja m ON m.id = r.meja_id";

    @Override
    protected Reservasi mapRow(ResultSet rs) throws SQLException {
        Reservasi reservasi = new Reservasi();
        Date tanggal = rs.getDate("tanggal");
        Time jamMulai = rs.getTime("jam_mulai");
        Timestamp dibuat = rs.getTimestamp("dibuat");
        Timestamp diubah = rs.getTimestamp("diubah");

        reservasi.setId(rs.getInt("id"));
        reservasi.setKodeBooking(rs.getString("kode_booking"));
        reservasi.setPelangganId(rs.getInt("pelanggan_id"));
        reservasi.setMejaId(rs.getInt("meja_id"));
        reservasi.setTanggal(tanggal == null ? null : tanggal.toLocalDate());
        reservasi.setJamMulai(jamMulai == null ? null : jamMulai.toLocalTime());
        reservasi.setDurasiMenit(rs.getInt("durasi_menit"));
        reservasi.setJumlahOrang(rs.getInt("jumlah_orang"));
        reservasi.setStatus(rs.getString("status"));
        reservasi.setBiayaLayanan(rs.getDouble("biaya_layanan"));
        reservasi.setCatatan(rs.getString("catatan"));
        reservasi.setDibuat(dibuat == null ? null : dibuat.toLocalDateTime());
        reservasi.setDiubah(diubah == null ? null : diubah.toLocalDateTime());
        reservasi.setNamaPelanggan(rs.getString("nama_pelanggan"));
        reservasi.setNomorMeja(rs.getString("nomor_meja"));
        return reservasi;
    }

    @Override
    public List<Reservasi> findAll() throws SQLException {
        return queryList(SELECT_JOIN + " ORDER BY r.tanggal DESC, r.jam_mulai, r.id", null);
    }

    @Override
    public Optional<Reservasi> findById(int id) throws SQLException {
        return queryOne(SELECT_JOIN + " WHERE r.id = ?",
                statement -> statement.setInt(1, id));
    }

    public List<Reservasi> findByTanggal(LocalDate tanggal) throws SQLException {
        return queryList(SELECT_JOIN + " WHERE r.tanggal = ? ORDER BY r.jam_mulai, r.id",
                statement -> statement.setDate(1, Date.valueOf(tanggal)));
    }

    /** Pencarian opsional berdasarkan nama pelanggan dan/atau tanggal. */
    public List<Reservasi> cari(String namaPelanggan, LocalDate tanggal) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_JOIN).append(" WHERE 1 = 1");
        List<Object> parameter = new ArrayList<>();

        if (namaPelanggan != null && !namaPelanggan.isBlank()) {
            sql.append(" AND LOWER(p.nama) LIKE ?");
            parameter.add("%" + namaPelanggan.trim().toLowerCase() + "%");
        }
        if (tanggal != null) {
            sql.append(" AND r.tanggal = ?");
            parameter.add(Date.valueOf(tanggal));
        }
        sql.append(" ORDER BY r.tanggal DESC, r.jam_mulai, r.id");

        return queryList(sql.toString(), statement -> {
            for (int i = 0; i < parameter.size(); i++) {
                Object value = parameter.get(i);
                if (value instanceof Date) {
                    statement.setDate(i + 1, (Date) value);
                } else {
                    statement.setString(i + 1, value.toString());
                }
            }
        });
    }

    /**
     * Mencari meja yang kapasitasnya cukup dan tidak memiliki reservasi bentrok.
     * reservasiId dipakai saat edit agar reservasi yang sedang diedit tidak
     * dianggap sebagai jadwal bentrok dengan dirinya sendiri.
     */
    public List<Meja> findMejaTersedia(LocalDate tanggal, LocalTime jamMulai,
                                       int durasiMenit, int jumlahOrang,
                                       int reservasiId) throws SQLException {
        String sql = "SELECT m.id, m.nomor, m.kapasitas, m.tipe, m.biaya_dasar "
                + "FROM meja m "
                + "WHERE m.kapasitas >= ? "
                + "AND NOT EXISTS ("
                + " SELECT 1 FROM reservasi r "
                + " WHERE r.meja_id = m.id AND r.tanggal = ? "
                + " AND r.status <> 'Batal' AND r.id <> ? "
                + " AND r.jam_mulai < ADDTIME(?, SEC_TO_TIME(? * 60)) "
                + " AND ADDTIME(r.jam_mulai, SEC_TO_TIME(r.durasi_menit * 60)) > ?"
                + ") ORDER BY m.nomor";

        List<Meja> hasil = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, jumlahOrang);
            statement.setDate(2, Date.valueOf(tanggal));
            statement.setInt(3, reservasiId);
            statement.setTime(4, Time.valueOf(jamMulai));
            statement.setInt(5, durasiMenit);
            statement.setTime(6, Time.valueOf(jamMulai));

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Meja(
                            rs.getInt("id"),
                            rs.getString("nomor"),
                            rs.getInt("kapasitas"),
                            rs.getString("tipe"),
                            rs.getDouble("biaya_dasar")));
                }
            }
        }
        return hasil;
    }

    /** Membuka koneksi yang akan dikelola sebagai satu transaksi oleh Service. */
    public Connection bukaKoneksiTransaksi() throws SQLException {
        return getConnection();
    }

    /** Mengunci baris meja agar dua proses simpan tidak meloloskan jadwal bentrok. */
    public boolean kunciMeja(Connection connection, int mejaId) throws SQLException {
        String sql = "SELECT id FROM meja WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, mejaId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Mengecek bentrok menggunakan koneksi transaksi yang sama. */
    public boolean adaBentrok(Connection connection, int mejaId, LocalDate tanggal,
                              LocalTime jamMulai, int durasiMenit,
                              int reservasiYangDiabaikan) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservasi "
                + "WHERE meja_id = ? AND tanggal = ? AND status <> 'Batal' "
                + "AND id <> ? "
                + "AND jam_mulai < ADDTIME(?, SEC_TO_TIME(? * 60)) "
                + "AND ADDTIME(jam_mulai, SEC_TO_TIME(durasi_menit * 60)) > ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, mejaId);
            statement.setDate(2, Date.valueOf(tanggal));
            statement.setInt(3, reservasiYangDiabaikan);
            statement.setTime(4, Time.valueOf(jamMulai));
            statement.setInt(5, durasiMenit);
            statement.setTime(6, Time.valueOf(jamMulai));
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Implementasi kontrak CRUD untuk insert biasa. */
    @Override
    public void insert(Reservasi data) throws SQLException {
        String sql = "INSERT INTO reservasi "
                + "(kode_booking, pelanggan_id, meja_id, tanggal, jam_mulai, "
                + "durasi_menit, jumlah_orang, status, biaya_layanan, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        executeUpdate(sql, statement -> {
            statement.setString(1, data.getKodeBooking());
            statement.setInt(2, data.getPelangganId());
            statement.setInt(3, data.getMejaId());
            statement.setDate(4, Date.valueOf(data.getTanggal()));
            statement.setTime(5, Time.valueOf(data.getJamMulai()));
            statement.setInt(6, data.getDurasiMenit());
            statement.setInt(7, data.getJumlahOrang());
            statement.setString(8, data.getStatus());
            statement.setDouble(9, data.getBiayaLayanan());
            statement.setString(10, data.getCatatan());
        });
    }

    /** Implementasi kontrak CRUD untuk update biasa. */
    @Override
    public int update(Reservasi data) throws SQLException {
        String sql = "UPDATE reservasi SET pelanggan_id = ?, meja_id = ?, tanggal = ?, "
                + "jam_mulai = ?, durasi_menit = ?, jumlah_orang = ?, status = ?, "
                + "biaya_layanan = ?, catatan = ? WHERE id = ?";
        return executeUpdate(sql, statement -> {
            statement.setInt(1, data.getPelangganId());
            statement.setInt(2, data.getMejaId());
            statement.setDate(3, Date.valueOf(data.getTanggal()));
            statement.setTime(4, Time.valueOf(data.getJamMulai()));
            statement.setInt(5, data.getDurasiMenit());
            statement.setInt(6, data.getJumlahOrang());
            statement.setString(7, data.getStatus());
            statement.setDouble(8, data.getBiayaLayanan());
            statement.setString(9, data.getCatatan());
            statement.setInt(10, data.getId());
        });
    }

    /** INSERT di dalam transaksi yang sedang dikelola Service. */
    public void insert(Connection connection, Reservasi data) throws SQLException {
        String sql = "INSERT INTO reservasi "
                + "(kode_booking, pelanggan_id, meja_id, tanggal, jam_mulai, "
                + "durasi_menit, jumlah_orang, status, biaya_layanan, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(statement, data);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    data.setId(keys.getInt(1));
                }
            }
        }
    }

    /** Memastikan reservasi masih aktif di dalam transaksi yang sama. */
    public boolean masihAktif(Connection connection, int id) throws SQLException {
        String sql = "SELECT status FROM reservasi WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String status = rs.getString("status");
                return !"Selesai".equals(status) && !"Batal".equals(status);
            }
        }
    }

    /** UPDATE di dalam transaksi yang sedang dikelola Service. */
    public int update(Connection connection, Reservasi data) throws SQLException {
        String sql = "UPDATE reservasi SET pelanggan_id = ?, meja_id = ?, tanggal = ?, "
                + "jam_mulai = ?, durasi_menit = ?, jumlah_orang = ?, status = ?, "
                + "biaya_layanan = ?, catatan = ? "
                + "WHERE id = ? AND status NOT IN ('Selesai', 'Batal')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, data.getPelangganId());
            statement.setInt(2, data.getMejaId());
            statement.setDate(3, Date.valueOf(data.getTanggal()));
            statement.setTime(4, Time.valueOf(data.getJamMulai()));
            statement.setInt(5, data.getDurasiMenit());
            statement.setInt(6, data.getJumlahOrang());
            statement.setString(7, data.getStatus());
            statement.setDouble(8, data.getBiayaLayanan());
            statement.setString(9, data.getCatatan());
            statement.setInt(10, data.getId());
            return statement.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement statement, Reservasi data) throws SQLException {
        statement.setString(1, data.getKodeBooking());
        statement.setInt(2, data.getPelangganId());
        statement.setInt(3, data.getMejaId());
        statement.setDate(4, Date.valueOf(data.getTanggal()));
        statement.setTime(5, Time.valueOf(data.getJamMulai()));
        statement.setInt(6, data.getDurasiMenit());
        statement.setInt(7, data.getJumlahOrang());
        statement.setString(8, data.getStatus());
        statement.setDouble(9, data.getBiayaLayanan());
        statement.setString(10, data.getCatatan());
    }

    public int updateStatus(int id, String status) throws SQLException {
        return executeUpdate(
                "UPDATE reservasi SET status = ? WHERE id = ? "
                        + "AND status NOT IN ('Selesai', 'Batal')",
                statement -> {
                    statement.setString(1, status);
                    statement.setInt(2, id);
                });
    }

    /** Delete pada modul reservasi adalah soft delete: status menjadi Batal. */
    @Override
    public int delete(int id) throws SQLException {
        return executeUpdate(
                "UPDATE reservasi SET status = 'Batal' "
                        + "WHERE id = ? AND status NOT IN ('Selesai', 'Batal')",
                statement -> statement.setInt(1, id));
    }
}
