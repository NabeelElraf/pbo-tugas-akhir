# Sistem Reservasi Restoran

Aplikasi desktop Java untuk mengelola data pelanggan, meja, dan reservasi restoran.
Tugas akhir mata kuliah Pemrograman Berorientasi Objek (PBO).

## Fitur

- **Dashboard** — ringkasan jumlah pelanggan dan meja yang tersimpan di database.
- **Data Pelanggan** — lihat, tambah, ubah, dan hapus pelanggan.
- **Data Meja** — lihat, tambah, ubah, dan hapus meja, dengan filter berdasarkan tipe.
- **Reservasi** — tambah, ubah, dan batalkan reservasi; cari berdasarkan nama
  pelanggan atau tanggal; cek meja yang tersedia pada jam tertentu; kode booking
  dan biaya layanan dihitung otomatis.

## Teknologi

| | |
|---|---|
| Bahasa | Java 17 |
| Build | Maven |
| Database | MySQL (JDBC) |
| GUI | Java Swing |

Driver yang dipakai: `mysql-connector-j` 8.2.0, dikelola lewat `pom.xml`.

## Struktur project

```text
src/main/java/com/Restoran/
├── Main.java                  entry point aplikasi
├── backend/
│   ├── DatabaseConnection.java
│   ├── TestKoneksiDatabase.java
│   ├── Model/                 bentuk data (Meja, Pelanggan, Reservasi)
│   ├── Repository/            query SQL
│   ├── Service/               validasi dan aturan bisnis
│   └── Controller/            penghubung GUI dengan Service
└── frontend/
    ├── MainFrame.java         jendela utama + sidebar
    ├── Panel/                 halaman Dashboard, Reservasi, Meja, Pelanggan
    └── Dialog/                form tambah/ubah data
```

Alur satu fitur:

```text
Panel/Dialog → Controller → Service → Repository → MySQL
```

Tampilan tidak pernah menulis SQL langsung. Semua query ada di `Repository`.

## Menjalankan aplikasi

### 1. Siapkan database

Pastikan MySQL aktif, lalu jalankan dari folder `sql/`:

```bash
mysql -u root -p < 01-schema.sql
mysql -u root -p < 02-seed.sql
```

`01-schema.sql` membuat database `reservasi_resto` beserta ketiga tabel.
`02-seed.sql` mengisi data contoh.

> Kedua script ini menghapus data lama. `01-schema.sql` memakai `DROP DATABASE`,
> `02-seed.sql` memakai `DELETE`. Jangan dijalankan ulang setelah ada data yang
> ingin dipertahankan.

### 2. Sesuaikan koneksi

Buka `src/main/java/com/Restoran/backend/DatabaseConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3307/reservasi_resto";
private static final String USERNAME = "root";
private static final String PASSWORD = "";
```

Default-nya port `3307` (Laragon). Kalau MySQL-mu di port `3306`, ubah angkanya.

### 3. Jalankan

Buka folder project (yang berisi `pom.xml`) di IDE, lalu jalankan class
`com.Restoran.Main`. Maven akan mengunduh driver MySQL otomatis saat pertama kali.

Aplikasi akan mengecek koneksi database lebih dulu. Kalau gagal, muncul dialog
berisi pesan error, bukan jendela kosong.

Untuk memastikan project ter-compile tanpa membuka IDE:

```bash
mvn clean compile
```

## Tim

| Anggota | Bagian |
|---|---|
| Melvin | Fondasi project (`CrudRepository`, `BaseRepository`), `Main`, `MainFrame`, dashboard, database, kontrak `ReservasiService` |
| Nabeel | Modul Pelanggan |
| Jeremy | Modul Meja |
| Natha | Modul Reservasi (`ReservasiRepository`, `ReservasiServiceImpl`, `ReservasiController`, panel + form) |

## Catatan

- Folder `target/` adalah hasil build Maven, bukan source code.
- Jangan meng-commit password database pribadi.
