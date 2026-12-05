# Panduan Modul untuk Anggota

Dokumen ini menjelaskan bagian mana yang sudah disiapkan sebagai fondasi bersama,
dan apa yang harus dibuat sendiri oleh pemilik modul.

Fondasi bersama **tidak boleh diubah** tanpa koordinasi, karena dipakai ketiga modul.

---

## 1. Pembagian

| Disiapkan (fondasi) | Dibuat pemilik modul |
|---|---|
| `CrudRepository<T>` | `Model/` |
| `BaseRepository<T>` | `Repository/` |
| `DatabaseConnection` | `Service/` |
| `sql/01-schema.sql` | `Controller/` |
| `sql/02-seed.sql` | `Panel/` + `Dialog/` |

Pemilik modul menulis keenam bagian di atas untuk modulnya sendiri, dari model
sampai tampilan.

### Pengecualian: modul reservasi

Modul reservasi menyentuh dua modul lain sekaligus dan aturannya sudah dipaksa
oleh `CHECK` constraint, jadi kontraknya disiapkan lebih dulu:

| Disiapkan | Dibuat pemilik modul reservasi |
|---|---|
| `Model/Reservasi.java` | `Repository/ReservasiRepository.java` |
| `Service/ReservasiService.java` (interface) | `Service/ReservasiServiceImpl.java` |
| | `Controller/ReservasiController.java` |
| | `Panel/ReservasiPanel.java` + `Dialog/FormReservasi.java` |

`ReservasiService` hanya interface — daftar method beserta aturannya.
**Implementasi tetap milik pemilik modul.** `Model/Reservasi.java` ikut
disiapkan karena interface membutuhkan tipe datanya.

Bila bentuk model perlu ditambah, koordinasikan dulu karena dipakai bersama.

---

## 2. Package yang dipakai

```
com.Restoran.backend.Model
com.Restoran.backend.Repository
com.Restoran.backend.Service
com.Restoran.backend.Controller
com.Restoran.frontend.Panel
com.Restoran.frontend.Dialog
```

Huruf besar/kecil berpengaruh. Ikuti persis, jangan mengganti kapitalisasi
sebagian file saja.

---

## 3. Yang didapat dari `BaseRepository`

Wajib di-override:

```java
List<T>     findAll()          throws SQLException
Optional<T> findById(int id)   throws SQLException
void        insert(T data)     throws SQLException
int         update(T data)     throws SQLException
int         delete(int id)     throws SQLException

protected T mapRow(ResultSet rs) throws SQLException   // satu baris DB -> satu objek
```

Helper siap pakai:

```java
protected List<T>     queryList(String sql, Binder binder)     throws SQLException
protected Optional<T> queryOne(String sql, Binder binder)      throws SQLException
protected int         executeUpdate(String sql, Binder binder) throws SQLException
protected Connection  getConnection()                          throws SQLException

// Binder = lambda pengisi "?", boleh null kalau tidak ada parameter
s -> { s.setInt(1, id); }
```

Contoh minimal:

```java
public class ContohRepository extends BaseRepository<Contoh> {

    private static final String SELECT = "SELECT id, nama FROM contoh";

    @Override
    protected Contoh mapRow(ResultSet rs) throws SQLException {
        return new Contoh(rs.getInt("id"), rs.getString("nama"));
    }

    @Override
    public List<Contoh> findAll() throws SQLException {
        return queryList(SELECT + " ORDER BY id", null);
    }

    @Override
    public Optional<Contoh> findById(int id) throws SQLException {
        return queryOne(SELECT + " WHERE id = ?", s -> s.setInt(1, id));
    }
}
```

### Batasan `BaseRepository`

| Kebutuhan | Bisa lewat helper? | Cara |
|---|---|---|
| Query biasa (SELECT/INSERT/UPDATE/DELETE) | ya | `queryList`, `queryOne`, `executeUpdate` |
| Transaksi (beberapa perintah harus atomik) | tidak | pakai `getConnection()` langsung |
| `SELECT COUNT(*)` | tidak | pakai `getConnection()` langsung |
| Ambil id hasil INSERT | tidak | `getConnection()` + `RETURN_GENERATED_KEYS` |

Helper membuka dan menutup koneksi sendiri, jadi tidak bisa dipakai di dalam
blok transaksi.

---

## 4. Konvensi `Service`

**Standar modul ini:** `Service` menangkap `SQLException` dan menerjemahkannya.
`Controller` dan `Panel` tidak pernah menyentuh `SQLException`.

| Exception | Arti |
|---|---|
| `IllegalArgumentException` | kesalahan yang bisa diperbaiki pengguna: validasi, duplikat, bentrok, FK |
| `IllegalStateException` | kegagalan teknis database, tidak bisa diperbaiki pengguna |

Pola:

```java
public void tambah(X data) {
    validasi(data);                 // lempar IllegalArgumentException bila salah
    try {
        repository.insert(data);
    } catch (SQLException e) {
        throw terjemahkan(e);
    }
}

private RuntimeException terjemahkan(SQLException e) {
    return switch (e.getErrorCode()) {
        case 1062 -> new IllegalArgumentException("Data sudah ada.");
        case 1452 -> new IllegalArgumentException("Data yang dirujuk tidak ditemukan.");
        case 1451 -> new IllegalArgumentException("Data masih dipakai data lain.");
        case 3819 -> new IllegalArgumentException("Data melanggar aturan database.");
        default   -> new IllegalStateException("Kesalahan database: " + e.getMessage(), e);
    };
}
```

Dengan pola ini, panel cukup:

```java
try {
    controller.tambah(data);
} catch (IllegalArgumentException ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Data Tidak Valid",
            JOptionPane.WARNING_MESSAGE);
} catch (RuntimeException ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan",
            JOptionPane.ERROR_MESSAGE);
}
```

> Catatan: `MejaService` sudah mengikuti konvensi ini.
> `PelangganService` masih meneruskan `throws SQLException` ke panel.

### Kode error MySQL yang perlu diterjemahkan

| Kode | Penyebab |
|---|---|
| `1062` | duplikat pada kolom `UNIQUE` |
| `1451` | baris masih dirujuk `FOREIGN KEY` saat dihapus |
| `1452` | `FOREIGN KEY` menunjuk baris yang tidak ada |
| `3819` | `CHECK` constraint dilanggar |

---

## 5. `Controller`

Facade tipis. Tidak ada logika bisnis, tidak ada SQL.

```java
public class ContohController {
    private final ContohService service;

    public ContohController() { this(new ContohService()); }
    public ContohController(ContohService service) { this.service = service; }

    public List<Contoh> ambilSemua() { return service.ambilSemua(); }
    public void tambah(Contoh data) { service.tambah(data); }
}
```

---

## 6. Aturan database yang wajib divalidasi di `Service`

Database sudah memaksa aturan di bawah lewat `CHECK` dan `FOREIGN KEY`. Kalau
`Service` tidak memvalidasi lebih dulu, MySQL menolak dengan pesan berbahasa
Inggris yang langsung muncul di dialog.

### Tabel `pelanggan`

| Constraint | Aturan |
|---|---|
| `uk_pelanggan_telepon` | `telepon` unik |
| — | `nama` wajib, maksimal 80 karakter |
| — | `telepon` wajib, maksimal 20 karakter |
| — | `email` opsional, maksimal 120 karakter, harus berformat email |

### Tabel `meja`

| Constraint | Aturan |
|---|---|
| `uk_meja_nomor` | `nomor` unik |
| `ck_meja_kapasitas` | `kapasitas > 0` |
| `ck_meja_biaya_dasar` | `biaya_dasar >= 0` |
| — | `tipe` harus salah satu dari `Reguler`, `VIP`, `Outdoor` |

### Tabel `reservasi`

| Constraint | Aturan |
|---|---|
| `uk_reservasi_kode` | `kode_booking` unik |
| `ck_reservasi_jam` | `jam_mulai >= 11:00` dan `< 22:00` |
| `ck_reservasi_selesai` | `jam_mulai + durasi_menit <= 22:00` |
| `ck_reservasi_durasi` | `durasi_menit > 0` |
| `ck_reservasi_orang` | `jumlah_orang > 0` |
| `ck_reservasi_biaya` | `biaya_layanan >= 0` |
| `fk_reservasi_pelanggan` | `pelanggan_id` harus ada di tabel pelanggan |
| `fk_reservasi_meja` | `meja_id` harus ada di tabel meja |
| — | `jumlah_orang <= meja.kapasitas` |
| — | `status` harus salah satu dari `Baru`, `Dikonfirmasi`, `Selesai`, `Batal` |

Aturan yang **tidak** dipaksa database dan harus dicek sendiri:

- Satu meja tidak boleh dipesan dua kali pada jam yang bertabrakan di tanggal
  yang sama. Dua rentang bentrok bila `mulai_lama < selesai_baru` **dan**
  `selesai_lama > mulai_baru`. Reservasi berstatus `Batal` diabaikan.
- Reservasi berstatus `Selesai` atau `Batal` tidak boleh diubah lagi.

---

## 7. Aturan biaya layanan

Tidak ada di `CHECK`, tapi sudah terkunci di 16 baris `sql/02-seed.sql`:

| Tipe meja | `biaya_layanan` |
|---|---|
| Reguler | `biaya_dasar` (tetap per meja) |
| VIP | `biaya_dasar` (tetap per meja) |
| Outdoor | `biaya_dasar × jumlah_orang` |

Contoh: meja Outdoor dengan `biaya_dasar` 15000 dipesan 4 orang → 60000.
Meja VIP dengan `biaya_dasar` 50000 dipesan 8 orang → tetap 50000.

`biaya_layanan` dan `kode_booking` **dihitung di `Service`**, bukan diisi dari
form.

---

## 8. Checklist sebelum menyerahkan modul

- [ ] Enam bagian dibuat: Model, Repository, Service, Controller, Panel, Dialog.
- [ ] `Repository` extends `BaseRepository<Model>` dan meng-override kelima method `CrudRepository`.
- [ ] Tidak ada SQL di luar `Repository`.
- [ ] Tidak ada logika bisnis di `Controller`, `Panel`, atau `Dialog`.
- [ ] `Service` menerjemahkan `SQLException` menjadi `IllegalArgumentException` atau `IllegalStateException`.
- [ ] Setiap aturan di bagian 6 divalidasi dengan pesan berbahasa Indonesia.
- [ ] `mvn clean compile` berhasil.
- [ ] Modul sudah dicoba dengan data dari `sql/02-seed.sql`.

Untuk modul reservasi, tambahan:

- [ ] `ReservasiRepository` extends `BaseRepository<Reservasi>`.
- [ ] `ReservasiServiceImpl` **implements** `ReservasiService` dan mengisi seluruh method-nya.
- [ ] `kodeBooking` dan `biayaLayanan` dihitung di `ServiceImpl`, bukan diisi dari form.
- [ ] `Controller` menerima tipe `ReservasiService` (interface), bukan `ReservasiServiceImpl`.
