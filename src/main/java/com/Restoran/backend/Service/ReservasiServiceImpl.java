package com.Restoran.backend.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.Restoran.backend.Model.Meja;
import com.Restoran.backend.Model.Pelanggan;
import com.Restoran.backend.Model.Reservasi;
import com.Restoran.backend.Repository.MejaRepository;
import com.Restoran.backend.Repository.PelangganRepository;
import com.Restoran.backend.Repository.ReservasiRepository;

public class ReservasiServiceImpl implements ReservasiService {

    private static final LocalTime JAM_BUKA = LocalTime.of(11, 0);
    private static final LocalTime JAM_TUTUP = LocalTime.of(22, 0);
    private static final String STATUS_BATAL = "Batal";

    private final ReservasiRepository reservasiRepository;
    private final MejaRepository mejaRepository;
    private final PelangganRepository pelangganRepository;

    public ReservasiServiceImpl() {
        this(new ReservasiRepository(), new MejaRepository(), new PelangganRepository());
    }

    public ReservasiServiceImpl(ReservasiRepository reservasiRepository,
                                MejaRepository mejaRepository,
                                PelangganRepository pelangganRepository) {
        if (reservasiRepository == null || mejaRepository == null || pelangganRepository == null) {
            throw new IllegalArgumentException("Repository tidak boleh null.");
        }
        this.reservasiRepository = reservasiRepository;
        this.mejaRepository = mejaRepository;
        this.pelangganRepository = pelangganRepository;
    }

    @Override
    public List<Reservasi> ambilSemua() {
        try {
            return reservasiRepository.findAll();
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    @Override
    public List<Reservasi> ambilByTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal pencarian wajib diisi.");
        }
        try {
            return reservasiRepository.findByTanggal(tanggal);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    @Override
    public List<Reservasi> cari(String namaPelanggan, LocalDate tanggal) {
        try {
            return reservasiRepository.cari(namaPelanggan, tanggal);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    @Override
    public Optional<Reservasi> ambilById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID reservasi tidak valid.");
        }
        try {
            return reservasiRepository.findById(id);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    @Override
    public List<Pelanggan> ambilDaftarPelanggan() {
        try {
            return pelangganRepository.findAll();
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    @Override
    public List<Meja> cariMejaTersedia(LocalDate tanggal, LocalTime jamMulai,
                                      int durasiMenit, int jumlahOrang,
                                      int reservasiId) {
        validasiWaktuDanJumlah(tanggal, jamMulai, durasiMenit, jumlahOrang);
        if (reservasiId < 0) {
            throw new IllegalArgumentException("ID reservasi tidak valid.");
        }
        try {
            return reservasiRepository.findMejaTersedia(
                    tanggal, jamMulai, durasiMenit, jumlahOrang, reservasiId);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    @Override
    public void tambah(Reservasi reservasi) {
        validasiReservasi(reservasi);
        Meja meja = ambilMejaValid(reservasi.getMejaId(), reservasi.getJumlahOrang());
        pastikanPelangganAda(reservasi.getPelangganId());

        reservasi.setKodeBooking(buatKodeBooking(reservasi.getTanggal()));
        reservasi.setStatus("Baru");
        reservasi.setBiayaLayanan(hitungBiaya(meja, reservasi.getJumlahOrang()));

        try (Connection connection = reservasiRepository.bukaKoneksiTransaksi()) {
            connection.setAutoCommit(false);
            try {
                if (!reservasiRepository.kunciMeja(connection, reservasi.getMejaId())) {
                    throw new IllegalArgumentException("Meja yang dipilih tidak ditemukan.");
                }
                if (reservasiRepository.adaBentrok(connection, reservasi.getMejaId(),
                        reservasi.getTanggal(), reservasi.getJamMulai(),
                        reservasi.getDurasiMenit(), 0)) {
                    throw new IllegalArgumentException(
                            "Meja tersebut sudah dipesan pada rentang waktu yang dipilih. Silakan pilih meja atau waktu lain.");
                }
                reservasiRepository.insert(connection, reservasi);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    @Override
    public void ubah(Reservasi reservasi) {
        if (reservasi == null || reservasi.getId() <= 0) {
            throw new IllegalArgumentException("Data reservasi yang akan diedit tidak valid.");
        }
        Reservasi dataLama = ambilById(reservasi.getId())
                .orElseThrow(() -> new IllegalArgumentException("Data reservasi tidak ditemukan."));
        pastikanMasihBisaDiubah(dataLama);
        validasiReservasi(reservasi);

        if (!Reservasi.DAFTAR_STATUS.contains(reservasi.getStatus())
                || STATUS_BATAL.equals(reservasi.getStatus())) {
            throw new IllegalArgumentException(
                    "Status reservasi saat diedit harus Baru, Dikonfirmasi, atau Selesai. Gunakan tombol Batalkan Reservasi untuk pembatalan.");
        }

        Meja meja = ambilMejaValid(reservasi.getMejaId(), reservasi.getJumlahOrang());
        pastikanPelangganAda(reservasi.getPelangganId());
        reservasi.setKodeBooking(dataLama.getKodeBooking());
        reservasi.setBiayaLayanan(hitungBiaya(meja, reservasi.getJumlahOrang()));

        try (Connection connection = reservasiRepository.bukaKoneksiTransaksi()) {
            connection.setAutoCommit(false);
            try {
                if (!reservasiRepository.kunciMeja(connection, reservasi.getMejaId())) {
                    throw new IllegalArgumentException("Meja yang dipilih tidak ditemukan.");
                }
                if (reservasiRepository.adaBentrok(connection, reservasi.getMejaId(),
                        reservasi.getTanggal(), reservasi.getJamMulai(),
                        reservasi.getDurasiMenit(), reservasi.getId())) {
                    throw new IllegalArgumentException(
                            "Meja tersebut sudah dipesan pada rentang waktu yang dipilih. Silakan pilih meja atau waktu lain.");
                }
                int berubah = reservasiRepository.update(connection, reservasi);
                if (berubah == 0 && !reservasiRepository.masihAktif(connection, reservasi.getId())) {
                    throw new IllegalArgumentException(
                            "Reservasi tidak dapat diubah karena sudah selesai atau dibatalkan.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    @Override
    public void ubahStatus(int id, String status) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID reservasi tidak valid.");
        }
        if (status == null || !Reservasi.DAFTAR_STATUS.contains(status)) {
            throw new IllegalArgumentException("Status reservasi tidak valid.");
        }

        Reservasi data = ambilById(id)
                .orElseThrow(() -> new IllegalArgumentException("Data reservasi tidak ditemukan."));
        pastikanMasihBisaDiubah(data);

        try {
            int berubah = reservasiRepository.updateStatus(id, status);
            if (berubah == 0) {
                throw new IllegalArgumentException(
                        "Status reservasi tidak dapat diubah karena data sudah selesai atau dibatalkan.");
            }
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    @Override
    public void hapus(int id) {
        ubahStatus(id, STATUS_BATAL);
    }

    @Override
    public double hitungBiaya(int mejaId, int jumlahOrang) {
        if (jumlahOrang <= 0) {
            throw new IllegalArgumentException("Jumlah orang harus lebih dari 0.");
        }
        Meja meja;
        try {
            meja = mejaRepository.findById(mejaId)
                    .orElseThrow(() -> new IllegalArgumentException("Meja yang dipilih tidak ditemukan."));
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
        return hitungBiaya(meja, jumlahOrang);
    }

    private double hitungBiaya(Meja meja, int jumlahOrang) {
        if ("Outdoor".equals(meja.getTipe())) {
            return meja.getBiayaDasar() * jumlahOrang;
        }
        return meja.getBiayaDasar();
    }

    private Meja ambilMejaValid(int mejaId, int jumlahOrang) {
        try {
            Meja meja = mejaRepository.findById(mejaId)
                    .orElseThrow(() -> new IllegalArgumentException("Meja yang dipilih tidak ditemukan."));
            if (jumlahOrang > meja.getKapasitas()) {
                throw new IllegalArgumentException("Jumlah orang melebihi kapasitas meja "
                        + meja.getNomor() + " (maksimal " + meja.getKapasitas() + " orang).");
            }
            return meja;
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    private void pastikanPelangganAda(int pelangganId) {
        try {
            if (pelangganRepository.findById(pelangganId).isEmpty()) {
                throw new IllegalArgumentException("Pelanggan yang dipilih tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    private void validasiReservasi(Reservasi reservasi) {
        if (reservasi == null) {
            throw new IllegalArgumentException("Data reservasi tidak boleh kosong.");
        }
        if (reservasi.getPelangganId() <= 0) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        if (reservasi.getMejaId() <= 0) {
            throw new IllegalArgumentException("Meja wajib dipilih.");
        }
        validasiWaktuDanJumlah(reservasi.getTanggal(), reservasi.getJamMulai(),
                reservasi.getDurasiMenit(), reservasi.getJumlahOrang());
        if (reservasi.getCatatan() != null && reservasi.getCatatan().length() > 255) {
            throw new IllegalArgumentException("Catatan maksimal 255 karakter.");
        }
    }

    private void validasiWaktuDanJumlah(LocalDate tanggal, LocalTime jamMulai,
                                       int durasiMenit, int jumlahOrang) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal reservasi wajib diisi.");
        }
        if (jamMulai == null) {
            throw new IllegalArgumentException("Jam mulai reservasi wajib diisi.");
        }
        if (durasiMenit <= 0) {
            throw new IllegalArgumentException("Durasi reservasi harus lebih dari 0 menit.");
        }
        if (jumlahOrang <= 0) {
            throw new IllegalArgumentException("Jumlah orang harus lebih dari 0.");
        }
        if (jamMulai.isBefore(JAM_BUKA) || !jamMulai.isBefore(JAM_TUTUP)) {
            throw new IllegalArgumentException("Jam mulai reservasi harus antara 11:00 sampai sebelum 22:00.");
        }
        if (jamMulai.plusMinutes(durasiMenit).isAfter(JAM_TUTUP)) {
            throw new IllegalArgumentException("Reservasi harus selesai paling lambat pukul 22:00.");
        }
    }

    private void pastikanMasihBisaDiubah(Reservasi reservasi) {
        if ("Selesai".equals(reservasi.getStatus()) || STATUS_BATAL.equals(reservasi.getStatus())) {
            throw new IllegalArgumentException(
                    "Reservasi yang sudah selesai atau dibatalkan tidak dapat diubah lagi.");
        }
    }

    private String buatKodeBooking(LocalDate tanggalReservasi) {
        String tanggal = tanggalReservasi.format(DateTimeFormatter.BASIC_ISO_DATE);
        String suffix = UUID.randomUUID().toString().replace("-", "")
                .substring(0, 6).toUpperCase();
        return "RSV-" + tanggal + "-" + suffix;
    }

    private void rollback(Connection connection, Exception exception) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            exception.addSuppressed(rollbackException);
        }
    }

    private RuntimeException terjemahkan(SQLException e) {
        return switch (e.getErrorCode()) {
            case 1062 -> new IllegalArgumentException(
                    "Kode booking sudah digunakan. Silakan coba simpan kembali.", e);
            case 1452 -> new IllegalArgumentException(
                    "Pelanggan atau meja yang dipilih tidak ditemukan.", e);
            case 1451 -> new IllegalArgumentException(
                    "Data masih digunakan oleh data lain sehingga tidak dapat dihapus.", e);
            case 3819 -> new IllegalArgumentException(
                    "Data reservasi tidak memenuhi aturan database. Periksa jam, durasi, jumlah orang, dan biaya.", e);
            default -> new IllegalStateException(
                    "Terjadi kesalahan pada database: " + e.getMessage(), e);
        };
    }
}
