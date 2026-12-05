# Sistem Reservasi Restoran

Project tugas akhir mata kuliah Pemrograman Berorientasi Objek (PBO). Aplikasi ini dirancang untuk membantu petugas restoran mengelola data pelanggan, meja, dan reservasi melalui aplikasi desktop Java.

Project menggunakan Java 17, Maven, MySQL, JDBC, dan Java Swing. Pengerjaan dilakukan oleh empat anggota dengan pembagian **full-stack per modul**. Artinya, setiap anggota menangani modulnya dari pengolahan data sampai tampilan GUI, bukan dibagi menjadi tim frontend dan tim backend yang terpisah.

> **Status base project:** repository ini berisi struktur awal Maven, skema dan seed database, koneksi database, serta fondasi `CrudRepository` dan `BaseRepository`. Model, repository konkret, service, controller, dan tampilan aplikasi dikembangkan oleh anggota sesuai pembagian tugas.

---

## 1. Teknologi yang digunakan

| Teknologi               | Kegunaan                                      |
| ----------------------- | --------------------------------------------- |
| Java 17                 | Bahasa pemrograman utama                      |
| Maven                   | Mengelola dependency dan proses build project |
| MySQL                   | Menyimpan data aplikasi                       |
| JDBC                    | Menghubungkan Java dengan MySQL               |
| MySQL Connector/J 8.2.0 | Driver JDBC untuk MySQL                       |
| Java Swing              | Membuat tampilan aplikasi desktop             |
| Git dan GitHub          | Mengelola source code dan kolaborasi          |

Pastikan setiap anggota menggunakan JDK 17 dan database MySQL dengan konfigurasi yang sesuai. Project ini menggunakan driver MySQL Connector/J 8.2.0 yang dikelola melalui `pom.xml`.

## 2. Fitur aplikasi

Aplikasi direncanakan memiliki tiga modul utama:

### Modul Pelanggan

Digunakan untuk mengelola informasi pelanggan yang melakukan reservasi.

- Menampilkan daftar pelanggan.
- Menambahkan pelanggan.
- Mengubah data pelanggan.
- Menghapus data pelanggan sesuai aturan relasi database.
- Mencari data pelanggan.

### Modul Meja

Digunakan untuk mengelola meja yang tersedia di restoran.

- Menampilkan daftar meja.
- Menambahkan meja.
- Mengubah informasi meja.
- Menghapus meja apabila tidak memiliki riwayat reservasi yang menghalangi penghapusan.
- Menampilkan kapasitas dan tipe meja.

### Modul Reservasi

Digunakan untuk mengelola pemesanan meja oleh pelanggan.

- Membuat reservasi.
- Menampilkan daftar reservasi.
- Mencari reservasi.
- Mengubah informasi atau status reservasi.
- Membatalkan reservasi.
- Memeriksa kapasitas meja dan bentrok jadwal.
- Menampilkan ringkasan data pada dashboard.

Fitur reservasi harus mengikuti aturan bisnis yang disepakati, termasuk jam operasional 11.00 sampai 22.00, durasi pemesanan, jumlah orang, status reservasi, serta biaya layanan berdasarkan tipe meja.

## 3. Struktur project

Struktur package pada base project yang dibagikan saat ini menggunakan nama `com.Restoran` dan beberapa subpackage dengan huruf awal kapital, contohnya `backend.Repository`. Untuk menghindari error import, seluruh anggota harus mengikuti deklarasi package dan lokasi folder yang sudah ada. Java membedakan huruf besar dan kecil pada nama package dan import. Jika tim ingin menyesuaikannya ke konvensi package huruf kecil, lakukan perubahan folder, deklarasi `package`, dan seluruh `import` secara menyeluruh dalam satu commit sebelum anggota mulai membuat modul. Jangan mengubah kapitalisasi hanya pada sebagian file.

```text
tugas_akhir_pbo/
├── pom.xml
├── .gitignore
├── README.md
├── docs/
│   └── panduan-interface-abstract-repository.md
├── sql/
│   ├── 01-schema.sql
│   └── 02-seed.sql
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── Restoran/
    │   │           ├── Main.java
    │   │           ├── backend/
    │   │           │   ├── DatabaseConnection.java
    │   │           │   ├── TestKoneksiDatabase.java
    │   │           │   ├── Controller/
    │   │           │   ├── Model/
    │   │           │   ├── Repository/
    │   │           │   │   ├── CrudRepository.java
    │   │           │   │   └── BaseRepository.java
    │   │           │   └── Service/
    │   │           └── frontend/
    │   │               ├── Dialog/
    │   │               └── Panel/
    │   └── resources/
    └── test/
        └── java/
```

Folder yang masih kosong akan diisi selama pengerjaan modul. Git tidak menyimpan folder kosong, sehingga folder tersebut dapat muncul setelah anggota menambahkan file pertama.

### Tanggung jawab setiap bagian

| Bagian                 | Tanggung jawab                                                                           |
| ---------------------- | ---------------------------------------------------------------------------------------- |
| `Model`              | Merepresentasikan data yang digunakan aplikasi, misalnya Pelanggan, Meja, dan Reservasi. |
| `Repository`         | Menjalankan perintah SQL dan mengubah hasil query menjadi objek model.                   |
| `Service`            | Menjalankan aturan bisnis dan mengatur proses yang melibatkan beberapa operasi.          |
| `Controller`         | Menjadi penghubung antara tampilan GUI dengan service atau repository yang sesuai.       |
| `Panel`              | Menampilkan halaman atau bagian utama aplikasi.                                          |
| `Dialog`             | Menampilkan form untuk input atau perubahan data.                                        |
| `DatabaseConnection` | Menyediakan koneksi JDBC ke database MySQL.                                              |

Alur umum sebuah fitur adalah:

```text
Pengguna
   ↓
Panel / Dialog (Frontend)
   ↓
Controller
   ↓
Service (aturan bisnis)
   ↓
Repository (query SQL)
   ↓
BaseRepository / DatabaseConnection
   ↓
MySQL
```

Tidak semua operasi harus melewati Service yang sama. Namun, aturan bisnis penting, khususnya proses reservasi, harus ditempatkan di Service agar tidak tersebar di event tombol GUI atau query repository.

## 4. Penerapan Interface dan Abstract Class

Pada project ini, `CrudRepository<T>` dan `BaseRepository<T>` dipakai bersama untuk membuat pola kerja repository yang sama pada modul Pelanggan, Meja, dan Reservasi.

Gampangnya:

- **Interface `CrudRepository<T>` menentukan aturan:** setiap repository harus menyediakan operasi untuk menampilkan, mencari, menambah, mengubah, dan menghapus data.
- **Abstract Class `BaseRepository<T>` menyediakan alat bantu:** class ini menyiapkan fungsi JDBC umum agar setiap repository tidak perlu menulis ulang proses koneksi, pengisian parameter, dan pembacaan hasil query.
- **Repository konkret menjalankan kebutuhan tabelnya:** misalnya `PelangganRepository` menulis SQL untuk tabel `pelanggan`, sedangkan `MejaRepository` menulis SQL untuk tabel `meja`.

### 4.1 Interface: `CrudRepository<T>`

Lokasi: `src/main/java/com/Restoran/backend/Repository/CrudRepository.java`

Interface ini adalah kontrak operasi dasar repository. Interface menyebutkan method yang harus tersedia, tetapi tidak menentukan query SQL atau cara mengambil data dari MySQL.

| Method               | Kegunaan                                   |
| -------------------- | ------------------------------------------ |
| `findAll()`        | Mengambil seluruh data pada modul terkait. |
| `findById(int id)` | Mencari satu data berdasarkan ID.          |
| `insert(T data)`   | Menambahkan data baru.                     |
| `update(T data)`   | Mengubah data yang sudah ada.              |
| `delete(int id)`   | Menghapus data berdasarkan ID.             |

`T` adalah Generic Type, yaitu tipe objek yang digunakan. Contohnya, `CrudRepository<Pelanggan>` berarti kontrak tersebut digunakan untuk data Pelanggan. Untuk modul Meja, tipenya menjadi `Meja`.

### 4.2 Abstract Class: `BaseRepository<T>`

Lokasi: `src/main/java/com/Restoran/backend/Repository/BaseRepository.java`

Bayangkan `BaseRepository` sebagai kumpulan alat bantu yang dipakai bersama oleh semua repository. Setiap repository membutuhkan proses dasar yang mirip saat berbicara dengan MySQL: membuka koneksi, menyiapkan query, mengisi parameter, membaca hasil, lalu menutup resource. Proses umum tersebut sudah disediakan oleh `BaseRepository`.

| Bagian              | Fungsi sederhana                                                                         | Digunakan saat                                                                                  |
| ------------------- | ---------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------- |
| `Binder`          | Mengisi tanda `?` pada query dengan nilai yang dibutuhkan.                             | Query memerlukan parameter seperti ID, nama, tanggal, atau status.                              |
| `mapRow()`        | Mengubah satu baris hasil query (`ResultSet`) menjadi objek Java.                      | Repository membaca data. Setiap repository menentukan sendiri cara memetakan kolom ke modelnya. |
| `getConnection()` | Meminta koneksi dari `DatabaseConnection`.                                             | Repository akan menjalankan operasi database.                                                   |
| `queryList()`     | Menjalankan SELECT dan mengembalikan banyak data dalam `List<T>`.                      | Menampilkan daftar pelanggan, meja, atau reservasi.                                             |
| `queryOne()`      | Menjalankan SELECT dan mengembalikan satu data dalam `Optional<T>`.                    | Mencari pelanggan berdasarkan ID atau reservasi berdasarkan kode booking.                       |
| `executeUpdate()` | Menjalankan INSERT, UPDATE, atau DELETE dan mengembalikan jumlah baris yang terpengaruh. | Menambah, mengubah, atau menghapus data.                                                        |

`BaseRepository` bersifat abstract karena masih ada bagian yang harus ditentukan oleh repository turunannya. Salah satunya adalah `mapRow()`: bentuk objek Pelanggan berbeda dari objek Meja atau Reservasi, sehingga pemetaannya tidak bisa ditentukan satu kali untuk semua tabel.

Method helper di atas menggunakan `try-with-resources`. Dengan cara ini, `Connection`, `PreparedStatement`, dan `ResultSet` ditutup otomatis setelah operasi selesai.

### 4.3 Bagaimana keduanya dipakai bersama?

Urutannya seperti ini:

```text
CrudRepository<T>       -> menentukan operasi yang wajib tersedia
          |
          v
BaseRepository<T>       -> menyediakan helper JDBC bersama
          |
          v
PelangganRepository     -> menjalankan SQL untuk tabel pelanggan
MejaRepository          -> menjalankan SQL untuk tabel meja
ReservasiRepository     -> menjalankan SQL untuk tabel reservasi
```

Repository konkret menggunakan `extends BaseRepository<T>`. Karena `BaseRepository` sudah mengimplementasikan `CrudRepository<T>`, repository konkret mewarisi kontrak tersebut dan wajib melengkapi method CRUD yang belum diimplementasikan.

### 4.4 Kapan menggunakan helper yang tersedia?

| Kebutuhan                          | Helper yang digunakan             |
| ---------------------------------- | --------------------------------- |
| Menampilkan semua pelanggan        | `queryList()`                   |
| Mencari pelanggan dengan ID        | `queryOne()`                    |
| Mencari meja berdasarkan kapasitas | `queryList()` dengan `Binder` |
| Menambahkan pelanggan              | `executeUpdate()`               |
| Mengubah kapasitas meja            | `executeUpdate()`               |
| Menghapus pelanggan                | `executeUpdate()`               |

Jika query tidak memiliki tanda `?`, parameter `Binder` dapat diisi `null`. Jika query memiliki tanda `?`, berikan lambda untuk mengisi parameter tersebut.

### 4.5 Catatan khusus untuk transaksi reservasi

Helper `queryList()`, `queryOne()`, dan `executeUpdate()` masing-masing membuka dan menutup koneksinya sendiri. Helper tersebut cocok untuk operasi CRUD biasa.

Proses reservasi membutuhkan beberapa langkah yang harus berada dalam satu transaksi, misalnya mengunci meja, memeriksa bentrok jadwal, lalu menyimpan reservasi. Semua langkah itu harus menggunakan **satu objek `Connection` yang sama**, supaya dapat di-commit atau di-rollback sebagai satu kesatuan.

Karena itu, transaksi reservasi ditangani secara khusus melalui `ReservasiService`. Jangan memanggil helper biasa secara terpisah untuk setiap langkah transaksi karena setiap pemanggilan akan menggunakan koneksi sendiri.

**Panduan lebih lengkap:** baca [`docs/panduan-interface-abstract-repository.md`](docs/panduan-interface-abstract-repository.md). Dokumen tersebut menjelaskan konsep ini dari awal dengan analogi sederhana, contoh kode, dan latihan singkat.

## 5. Database

Database yang digunakan bernama `reservasi_resto` dan terdiri dari tiga tabel inti.

### 5.1 Tabel `pelanggan`

Menyimpan informasi pelanggan.

| Kolom       | Keterangan                         |
| ----------- | ---------------------------------- |
| `id`      | Primary key, auto increment.       |
| `nama`    | Nama pelanggan.                    |
| `telepon` | Nomor telepon dan bersifat UNIQUE. |
| `email`   | Email pelanggan, boleh kosong.     |
| `dibuat`  | Waktu data dibuat.                 |

Nomor telepon dibuat UNIQUE agar satu nomor tidak tersimpan sebagai beberapa data pelanggan. Repository atau Service perlu menangani kondisi ketika nomor telepon sudah digunakan.

### 5.2 Tabel `meja`

Menyimpan informasi meja restoran.

| Kolom           | Keterangan                              |
| --------------- | --------------------------------------- |
| `id`          | Primary key, auto increment.            |
| `nomor`       | Nomor meja dan bersifat UNIQUE.         |
| `kapasitas`   | Kapasitas maksimum meja.                |
| `tipe`        | `Reguler`, `VIP`, atau `Outdoor`. |
| `biaya_dasar` | Tarif dasar sesuai tipe meja.           |

### 5.3 Tabel `reservasi`

Menyimpan transaksi pemesanan meja.

| Kolom             | Keterangan                                               |
| ----------------- | -------------------------------------------------------- |
| `id`            | Primary key, auto increment.                             |
| `kode_booking`  | Kode reservasi dan bersifat UNIQUE.                      |
| `pelanggan_id`  | Foreign key ke `pelanggan.id`.                         |
| `meja_id`       | Foreign key ke `meja.id`.                              |
| `tanggal`       | Tanggal reservasi.                                       |
| `jam_mulai`     | Jam mulai reservasi.                                     |
| `durasi_menit`  | Lama pemakaian meja dalam menit.                         |
| `jumlah_orang`  | Jumlah orang yang akan menggunakan meja.                 |
| `status`        | `Baru`, `Dikonfirmasi`, `Selesai`, atau `Batal`. |
| `biaya_layanan` | Biaya layanan yang dicatat pada saat reservasi.          |
| `catatan`       | Catatan tambahan, boleh kosong.                          |
| `dibuat`        | Waktu data dibuat.                                       |
| `diubah`        | Waktu data terakhir diubah.                              |

Hubungan tabel:

- Satu pelanggan dapat memiliki banyak reservasi (1:M).
- Satu meja dapat muncul pada banyak reservasi di tanggal atau waktu yang berbeda (1:M).
- Setiap reservasi hanya terhubung ke satu pelanggan dan satu meja.
- Penghapusan pelanggan atau meja yang masih memiliki reservasi terkait akan ditolak oleh foreign key database.

Aturan kapasitas dan bentrok jadwal tidak cukup hanya mengandalkan constraint tabel. Aturan tersebut harus diperiksa pada proses bisnis di Java.

## 6. Persiapan lingkungan kerja

Sebelum mengerjakan modul, setiap anggota perlu menyiapkan:

1. JDK 17.
2. Apache Maven.
3. MySQL Server yang aktif.
4. Visual Studio Code atau IDE Java lain.
5. Extension Pack for Java pada VS Code jika menggunakan VS Code.
6. Extension Maven for Java untuk melihat dan menjalankan lifecycle Maven dari VS Code.

Pastikan perintah berikut dapat dijalankan pada terminal:

```powershell
java -version
javac -version
mvn -version
```

Jika `mvn` tidak dikenali, Maven belum terpasang atau folder `bin` Maven belum masuk ke PATH Windows. Extension VS Code membantu membaca dan mengelola project Maven, tetapi tidak otomatis menggantikan instalasi Maven pada terminal.

## 7. Cara clone dan setup project

### 7.1 Clone repository

Ganti URL di bawah dengan alamat repository GitHub kelompok.

```bash
git clone <URL_REPOSITORY>
cd tugas_akhir_pbo
```

Buka folder yang berisi `pom.xml` di VS Code. Jangan hanya membuka folder `src`.

### 7.2 Siapkan database

1. Jalankan MySQL Server.
2. Buka MySQL Workbench atau client MySQL.
3. Periksa konfigurasi host dan port MySQL lokal.
4. Buka dan jalankan `sql/01-schema.sql` satu kali untuk membuat database dan tabel.
5. Jalankan `sql/02-seed.sql` apabila membutuhkan data contoh.

**Peringatan untuk script SQL:**

- `01-schema.sql` menjalankan `DROP DATABASE IF EXISTS reservasi_resto`. Script ini menghapus database lama beserta seluruh datanya. Gunakan hanya saat setup awal atau ketika memang ingin reset database.
- `02-seed.sql` menjalankan `DELETE` pada ketiga tabel sebelum memasukkan data contoh. Menjalankan ulang script ini akan menghapus data yang telah dimasukkan sebelumnya.
- Jangan jalankan kedua script tersebut sembarangan setelah aplikasi mulai digunakan.

### 7.3 Sesuaikan koneksi database

Konfigurasi koneksi berada di:

`src/main/java/com/Restoran/backend/DatabaseConnection.java`

Method `getConnection()` mengembalikan objek `Connection` atau melempar `SQLException` jika koneksi gagal. Method ini tidak mengembalikan `null`, sehingga pemanggil dapat menangani kegagalan koneksi melalui `try-catch`.

Konfigurasi awal pada base project:

```java
String url = "jdbc:mysql://localhost:3307/reservasi_resto";
String username = "root";
String password = "";
```

Sesuaikan host, port, username, dan password dengan MySQL pada masing-masing laptop. Contohnya, jika MySQL berjalan pada port 3306, ubah `3307` menjadi `3306`.

Jangan mengubah nama database `reservasi_resto` tanpa koordinasi dengan anggota lain. Jangan mengunggah password pribadi ke GitHub.

### 7.4 Unduh dependency dan compile

Dari terminal pada folder yang berisi `pom.xml`, jalankan:

```bash
mvn clean compile
```

Maven akan membaca `pom.xml` dan mengunduh MySQL Connector/J yang dibutuhkan. Folder `target/` akan dibuat secara otomatis dan tidak perlu diunggah ke GitHub.

## 8. Menguji koneksi database

Sebelum mulai mengerjakan fitur, setiap anggota harus memastikan Java dapat terhubung ke database lokal.

1. Pastikan MySQL aktif.
2. Pastikan database `reservasi_resto` sudah dibuat.
3. Pastikan URL, port, username, dan password pada `DatabaseConnection.java` sesuai.
4. Buka `TestKoneksiDatabase.java`.
5. Jalankan method `main()` menggunakan tombol **Run** dari Java Extension di VS Code.

File berada di:

`src/main/java/com/Restoran/backend/TestKoneksiDatabase.java`

Jika koneksi berhasil, program menampilkan status berhasil, nama database, dan URL koneksi. Jika gagal, periksa pesan error, status MySQL, port, nama database, serta username dan password.

Setiap anggota sebaiknya mengirimkan konfirmasi bahwa test koneksi berhasil sebelum mulai mengerjakan modul. Dengan begitu, kendala konfigurasi laptop dapat diketahui lebih awal.

## 9. Pembagian jobdesk: Full-Stack per Module

Pengerjaan menggunakan sistem **Full-Stack per Module**. Setiap anggota bertanggung jawab terhadap satu modul dari pengolahan data hingga tampilan GUI. Dengan cara ini, anggota dapat memahami alur lengkap fitur yang dikerjakan.

### Melvin: Fondasi sistem dan integrasi

Fokus pada struktur bersama, database, aturan bisnis utama, dan integrasi seluruh modul.

**Tanggung jawab:**

- Menyiapkan struktur awal Maven dan repository GitHub.
- Membuat database `reservasi_resto` beserta relasi ketiga tabel.
- Menyiapkan `DatabaseConnection.java` untuk koneksi ke MySQL.
- Menyediakan `CrudRepository` sebagai Interface yang menjadi kontrak operasi CRUD.
- Menyediakan `BaseRepository` sebagai Abstract Class yang berisi helper JDBC bersama.
- Menentukan pola package, penamaan class, dan method yang digunakan seluruh anggota.
- Membuat `ReservasiService` untuk aturan bisnis utama reservasi, termasuk validasi kapasitas, pengecekan bentrok jadwal, perhitungan biaya layanan, dan pengelolaan transaksi.
- Menggabungkan dan memeriksa hasil pekerjaan tiap modul.
- Melakukan review Pull Request, testing integrasi, dan merge kode setelah diperiksa.

Melvin bertanggung jawab menjaga agar perubahan pada fondasi bersama tidak membuat modul anggota lain menjadi tidak kompatibel.

### Nabeel: Modul Pelanggan

Bertanggung jawab atas pengelolaan data pelanggan dari database sampai tampilan.

**Backend:**

- Membuat `Pelanggan.java` sebagai model untuk merepresentasikan data tabel pelanggan.
- Membuat `PelangganRepository.java` untuk menjalankan query dan operasi CRUD pelanggan.
- Membuat `PelangganService.java` untuk menangani kebutuhan dan validasi bisnis pada data pelanggan.
- Membuat `PelangganController.java` sebagai penghubung GUI dengan service.
- Memastikan operasi tambah, tampil, cari, ubah, dan hapus pelanggan berjalan pada MySQL.

**Frontend:**

- Membuat `PelangganPanel.java` sebagai tampilan utama modul pelanggan.
- Membuat `FormPelanggan.java` untuk input data pelanggan.
- Membuat tabel untuk menampilkan daftar pelanggan.
- Membuat form dan aksi untuk tambah, edit, serta hapus pelanggan.
- Menghubungkan setiap aksi GUI dengan method pada controller.

**Hasil modul yang diharapkan:** pengguna dapat melihat, mencari, menambah, mengubah, dan menghapus data pelanggan melalui GUI, dengan perubahan tersimpan pada database.

### Jeremy: Modul Meja

Bertanggung jawab atas pengelolaan data meja restoran dari database sampai tampilan.

**Backend:**

- Membuat `Meja.java` sebagai model untuk merepresentasikan data tabel meja.
- Membuat `MejaRepository.java` untuk menjalankan query dan operasi CRUD meja.
- Membuat `MejaService.java` untuk menangani aturan dan validasi data meja.
- Membuat `MejaController.java` sebagai penghubung GUI dengan service.
- Memastikan data nomor meja, kapasitas, tipe, dan biaya dasar tersimpan dengan benar di MySQL.

**Frontend:**

- Membuat `MejaPanel.java` sebagai tampilan utama modul meja.
- Membuat `FormMeja.java` untuk input dan perubahan data meja.
- Membuat tampilan daftar meja beserta kapasitas, tipe, dan biaya dasar.
- Membuat form tambah dan edit meja.
- Menghubungkan aksi GUI dengan controller.

**Hasil modul yang diharapkan:** pengguna dapat melihat dan mengelola data meja melalui GUI. Data meja yang memiliki reservasi terkait harus mengikuti aturan foreign key ketika akan dihapus.

### Natha: Modul Reservasi dan Dashboard

Bertanggung jawab atas tampilan utama aplikasi serta pengelolaan reservasi. Aturan bisnis utama reservasi menggunakan `ReservasiService` yang disiapkan oleh Melvin.

**Backend:**

- Membuat `Reservasi.java` sebagai model untuk merepresentasikan data tabel reservasi.
- Membuat `ReservasiRepository.java` untuk menjalankan query yang dibutuhkan modul reservasi.
- Membuat `ReservasiController.java` sebagai penghubung GUI dengan proses reservasi.
- Menyiapkan query untuk menampilkan daftar reservasi, pencarian reservasi, dan ringkasan data dashboard.
- Menghubungkan proses pembuatan dan perubahan reservasi dengan `ReservasiService` dari Melvin.
- Berkoordinasi dengan Melvin apabila membutuhkan method tambahan pada service atau repository.

**Frontend:**

- Membuat `MainFrame.java` sebagai window utama aplikasi.
- Membuat navigasi sidebar menggunakan `CardLayout` untuk berpindah antar-panel.
- Membuat `DashboardPanel.java` untuk menampilkan ringkasan data.
- Membuat `ReservasiPanel.java` untuk menampilkan dan mengelola daftar reservasi.
- Membuat `FormReservasi.java` untuk input dan perubahan reservasi.
- Menghubungkan tampilan reservasi dengan controller.

**Hasil modul yang diharapkan:** pengguna dapat melihat ringkasan dashboard, melihat dan mencari reservasi, serta membuat dan mengelola reservasi melalui GUI. Validasi kapasitas, bentrok jadwal, biaya, dan transaksi tetap dijalankan melalui `ReservasiService`.

## 10. Aturan kerja dan integrasi

Agar setiap modul dapat digabungkan tanpa banyak penyesuaian, semua anggota mengikuti aturan berikut.

1. **Gunakan struktur project yang sama.** Jangan membuat project Maven baru secara terpisah untuk setiap modul.
2. **Repository mengikuti fondasi bersama.** Setiap repository konkret harus mewarisi `BaseRepository<T>` dan mengikuti kontrak `CrudRepository<T>`.
3. **Jangan menulis SQL di GUI.** Panel dan dialog hanya menangani tampilan serta input. Operasi diteruskan ke Controller.
4. **Pisahkan tanggung jawab class.** Model menyimpan representasi data, Repository mengurus SQL, Service menangani aturan bisnis, Controller menghubungkan GUI dengan proses backend.
5. **Gunakan PreparedStatement.** Parameter query harus diikat melalui parameter, bukan digabung langsung ke string SQL.
6. **Tutup resource JDBC.** Gunakan try-with-resources untuk koneksi, statement, dan result set.
7. **Jangan mengubah skema database sepihak.** Perubahan tabel, nama kolom, tipe data, atau kontrak method harus dibicarakan terlebih dahulu.
8. **Uji fitur sebelum Pull Request.** Pastikan fitur yang dikerjakan dapat dijalankan dan tidak merusak modul lain.
9. **Koordinasikan perubahan file bersama.** Terutama `DatabaseConnection`, `CrudRepository`, `BaseRepository`, `ReservasiService`, dan skema database.
10. **Pahami kode yang dibuat.** Setiap anggota perlu dapat menjelaskan alur fitur dan alasan penggunaan class yang dibuat.

## 11. Alur GitHub yang digunakan

Gunakan branch terpisah agar pekerjaan anggota tidak langsung mengubah branch utama.

- `main`: versi stabil yang siap dipresentasikan atau dikumpulkan.
- `develop`: tempat menggabungkan hasil pekerjaan yang sudah diperiksa.
- `feature/...`: branch untuk pekerjaan masing-masing modul.

Contoh nama branch:

```text
feature/modul-pelanggan
feature/modul-meja
feature/modul-reservasi-dashboard
feature/reservasi-service
```

Alur kerja:

```text
main
  └── develop
        ├── feature/modul-pelanggan
        ├── feature/modul-meja
        ├── feature/modul-reservasi-dashboard
        └── feature/reservasi-service
                 ↓
            Pull Request
                 ↓
              develop
                 ↓
          Testing integrasi
                 ↓
               main
```

Langkah umum anggota:

```bash
git checkout develop
git pull origin develop
git checkout -b feature/nama-modul
```

Setelah pekerjaan selesai:

```bash
git add .
git commit -m "feat: menambahkan modul pelanggan"
git push -u origin feature/nama-modul
```

Buat Pull Request dari branch fitur menuju `develop`. Jangan push langsung ke `main` atau menggabungkan perubahan ke `develop` tanpa pemeriksaan.

## 12. Checklist sebelum mengerjakan modul

Setiap anggota perlu memastikan hal berikut:

- [ ] Repository berhasil di-clone.
- [ ] Project terbuka dari folder yang berisi `pom.xml`.
- [ ] JDK 17 terdeteksi.
- [ ] Maven dapat dijalankan.
- [ ] Database MySQL aktif.
- [ ] Database `reservasi_resto` sudah dibuat.
- [ ] Konfigurasi koneksi sesuai dengan MySQL lokal.
- [ ] `TestKoneksiDatabase.java` berhasil dijalankan.
- [ ] Project berhasil menjalankan `mvn clean compile`.
- [ ] Anggota memahami alur modul dan kontrak method yang digunakan.

---

## 13. Catatan penting

- Base project belum merupakan aplikasi akhir. Folder modul disediakan sebagai tempat pengembangan sesuai pembagian tugas.
- Jangan menganggap folder `target/` sebagai source code. Folder tersebut adalah hasil build Maven dan tidak perlu di-commit.
- Jangan mengunggah password database pribadi atau file konfigurasi lokal ke GitHub.
- Jangan menjalankan ulang script SQL yang menghapus data tanpa memastikan data lama memang boleh dihapus.
- Bila ada perubahan pada kontrak Interface, Abstract Class, database, atau service reservasi, diskusikan dengan anggota yang mengelola fondasi sebelum perubahan digabungkan.

**Tujuan akhir project:** menghasilkan aplikasi reservasi restoran berbasis Java yang dapat digunakan, terhubung dengan MySQL, memiliki pembagian class yang jelas, dan menerapkan konsep OOP secara tepat serta dapat dijelaskan oleh seluruh anggota kelompok.
