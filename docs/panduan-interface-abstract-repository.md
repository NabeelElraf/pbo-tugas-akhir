# Panduan Memahami Interface dan BaseRepository

Dokumen ini dibuat untuk membantu anggota kelompok memahami mengapa project RestoReserve menggunakan `CrudRepository<T>` dan `BaseRepository<T>`, apa fungsi setiap bagian, serta bagaimana menggunakannya ketika membuat repository Pelanggan, Meja, atau Reservasi.

Penjelasan di bawah mengikuti kode yang tersedia pada base project. Baca sambil membuka file Java yang disebutkan agar hubungan antara penjelasan dan source code lebih mudah dipahami.

## 1. Masalah yang ingin diselesaikan

RestoReserve memiliki tiga tabel utama: `pelanggan`, `meja`, dan `reservasi`. Ketiga tabel mempunyai kebutuhan operasi database yang mirip:

- menampilkan data;
- mencari satu data;
- menambahkan data;
- mengubah data;
- menghapus data.

Setiap operasi juga membutuhkan proses JDBC yang hampir sama: membuka koneksi, menyiapkan SQL, mengisi parameter, menjalankan query, membaca hasil, dan menutup resource.

Kalau semua proses tersebut ditulis ulang di setiap repository, akan banyak kode yang berulang. Jika ada perubahan cara membuka koneksi atau membaca hasil query, perubahan itu juga harus dilakukan di banyak file.

`BaseRepository` dibuat untuk menaruh helper JDBC yang dipakai bersama. Dengan demikian, setiap repository bisa lebih fokus pada SQL dan data dari tabel yang menjadi tanggung jawabnya.

## 2. Gambaran sederhana

Bayangkan `BaseRepository` sebagai kotak peralatan bersama.

- `PelangganRepository` menggunakan alat tersebut untuk mengelola data pelanggan.
- `MejaRepository` menggunakan alat yang sama untuk mengelola data meja.
- `ReservasiRepository` menggunakan alat yang sama untuk mengelola data reservasi.

Ketiganya memakai cara dasar yang sama untuk berkomunikasi dengan MySQL, tetapi masing-masing tetap menulis query sesuai tabelnya.

Gambaran hubungannya:

```text
CrudRepository<T>
Menentukan operasi dasar yang harus tersedia
          |
          v
BaseRepository<T>
Menyediakan helper JDBC yang digunakan bersama
          |
          +--------------------+--------------------+
          |                    |                    |
          v                    v                    v
PelangganRepository     MejaRepository     ReservasiRepository
SQL tabel pelanggan    SQL tabel meja     SQL tabel reservasi
```

## 3. Memahami Generic `<T>`

Huruf `T` pada `CrudRepository<T>` dan `BaseRepository<T>` disebut Generic Type. Untuk sekarang, pahami saja bahwa `T` adalah penanda jenis objek yang sedang ditangani.

Contohnya:

```java
BaseRepository<Pelanggan>
BaseRepository<Meja>
BaseRepository<Reservasi>
```

Artinya helper yang sama dapat digunakan untuk objek Pelanggan, Meja, atau Reservasi. Kita tidak perlu membuat `BaseRepositoryPelanggan`, `BaseRepositoryMeja`, dan `BaseRepositoryReservasi` secara terpisah.

## 4. Interface: `CrudRepository<T>`

**Lokasi file:**

`src/main/java/com/Restoran/backend/Repository/CrudRepository.java`

Interface adalah kontrak. Dalam project ini, `CrudRepository<T>` menentukan operasi dasar yang harus dimiliki repository.

Isi kontrak pada base project:

```java
public interface CrudRepository<T> {
    List<T> findAll() throws SQLException;

    Optional<T> findById(int id) throws SQLException;

    void insert(T data) throws SQLException;

    void update(T data) throws SQLException;

    void delete(int id) throws SQLException;
}
```

Arti setiap method:

| Method               | Artinya                            | Contoh kebutuhan                       |
| -------------------- | ---------------------------------- | -------------------------------------- |
| `findAll()`        | Mengambil semua data               | Menampilkan seluruh pelanggan          |
| `findById(int id)` | Mengambil satu data berdasarkan ID | Melihat detail meja dengan ID tertentu |
| `insert(T data)`   | Menambahkan data                   | Menyimpan pelanggan baru               |
| `update(T data)`   | Mengubah data                      | Mengubah kapasitas meja                |
| `delete(int id)`   | Menghapus data berdasarkan ID      | Menghapus pelanggan yang boleh dihapus |

`T` akan diganti dengan model yang dipakai. Contohnya, repository pelanggan menggunakan `CrudRepository<Pelanggan>` melalui pewarisan `BaseRepository<Pelanggan>`.

**Hal yang perlu diingat:** Interface menentukan method apa yang harus tersedia, bukan menuliskan query SQL untuk semua tabel. Query tetap dibuat oleh repository konkret.

## 5. Abstract Class: `BaseRepository<T>`

**Lokasi file:**

`src/main/java/com/Restoran/backend/Repository/BaseRepository.java`

Deklarasi class:

```java
public abstract class BaseRepository<T>
        implements CrudRepository<T> {
```

Bacanya:

- `abstract class BaseRepository<T>`: BaseRepository adalah class dasar yang tidak dibuat menjadi objek langsung dan dapat diwarisi class lain.
- `implements CrudRepository<T>`: BaseRepository menyatakan bahwa ia mengikuti kontrak operasi CRUD.
- `<T>`: jenis modelnya ditentukan oleh class turunan.

BaseRepository menyediakan beberapa helper JDBC. Helper ini dapat digunakan oleh repository turunannya karena method-nya berakses `protected`.

### 5.1 `Binder`

```java
@FunctionalInterface
protected interface Binder {
    void bind(PreparedStatement statement) throws SQLException;
}
```

`Binder` membantu mengisi tanda `?` pada query SQL.

Contoh query:

```sql
SELECT * FROM pelanggan WHERE id = ?
```

Contoh Binder:

```java
statement -> statement.setInt(1, id)
```

Artinya nilai `id` dimasukkan ke parameter pertama pada `PreparedStatement`.

Contoh pengisian parameter lain:

```java
statement -> statement.setString(1, nama)
```

`Binder` dibuat sebagai functional interface karena hanya memiliki satu abstract method, sehingga bisa ditulis ringkas menggunakan lambda. Jika query tidak memiliki tanda `?`, Binder boleh diisi `null`.

**Gunakan Binder ketika:** query memiliki parameter seperti ID, nama, nomor telepon, tanggal, jam, status, atau nilai lain yang berasal dari program.

### 5.2 `mapRow()`

```java
protected abstract T mapRow(ResultSet resultSet)
        throws SQLException;
```

Database mengembalikan hasil SELECT dalam bentuk `ResultSet`. Program biasanya membutuhkan hasil tersebut sebagai objek Java.

`mapRow()` bertugas mengubah satu baris `ResultSet` menjadi objek model.

Method ini abstract karena setiap model memiliki kolom yang berbeda. Repository Pelanggan memetakan kolom pelanggan, Repository Meja memetakan kolom meja, dan Repository Reservasi memetakan kolom reservasi.

**Gunakan `mapRow()` ketika:** repository membaca baris data dari hasil SELECT. Setiap repository konkret wajib menentukan cara membentuk objek modelnya.

### 5.3 `getConnection()`

```java
protected Connection getConnection() throws SQLException {
    return DatabaseConnection.getConnection();
}
```

Method ini meminta koneksi dari `DatabaseConnection`. Tujuannya agar repository tidak perlu menulis URL, username, password, atau membuat konfigurasi koneksi sendiri.

**Gunakan ketika:** repository akan menjalankan query database. Helper lain dalam BaseRepository sudah memanggil method ini, sehingga biasanya anggota tidak perlu memanggilnya langsung.

### 5.4 `queryList()`

```java
protected List<T> queryList(String sql, Binder binder)
        throws SQLException
```

Method ini menjalankan SELECT yang dapat menghasilkan banyak baris dan mengembalikannya sebagai `List<T>`.

Mengapa Binder bernilai `null`? Karena query tersebut tidak mempunyai tanda `?` yang perlu diisi.

Di dalam `queryList()`, BaseRepository membuka koneksi, menyiapkan statement, mengisi parameter jika ada, menjalankan SELECT, membaca semua baris, memanggil `mapRow()` untuk setiap baris, lalu mengembalikan hasil sebagai List. Resource JDBC ditutup otomatis oleh `try-with-resources`.

**Gunakan `queryList()` ketika:** ingin menampilkan daftar data atau hasil pencarian yang mungkin berisi lebih dari satu baris.

### 5.5 `queryOne()`

```java
protected Optional<T> queryOne(String sql, Binder binder)
        throws SQLException
```

Method ini digunakan untuk SELECT yang diharapkan menghasilkan paling banyak satu baris. Hasilnya dibungkus dalam `Optional<T>`.

**Gunakan `queryOne()` ketika:** mencari satu data berdasarkan ID, kode booking, atau nilai unik lainnya.

### 5.6 `executeUpdate()`

```java
protected int executeUpdate(String sql, Binder binder)
        throws SQLException
```

Method ini menjalankan perintah yang mengubah isi database:

- `INSERT`: menambahkan data;
- `UPDATE`: mengubah data;
- `DELETE`: menghapus data.

Contoh implementasi `insert()` di `PelangganRepository`:

```java
@Override
public void insert(Pelanggan data) throws SQLException {
    String sql = "INSERT INTO pelanggan (nama, telepon, email) "
               + "VALUES (?, ?, ?)";

    executeUpdate(sql, statement -> {
        statement.setString(1, data.getNama());
        statement.setString(2, data.getTelepon());
        statement.setString(3, data.getEmail());
    });
}
```

Method `executeUpdate()` mengembalikan jumlah baris yang terpengaruh. Pada contoh di atas, nilai tersebut tidak disimpan karena kontrak `CrudRepository` pada base project menetapkan `insert()` bertipe `void`. Jika tim ingin mengembalikan jumlah baris dari method repository, ubah kontrak Interface dan seluruh implementasinya bersama-sama; jangan mengubahnya hanya pada satu repository.

**Gunakan `executeUpdate()` ketika:** menulis method insert, update, atau delete di repository konkret.

## 7. Ringkasan: helper mana dipakai kapan?

| Kebutuhan                                     | Method                        |
| --------------------------------------------- | ----------------------------- |
| Menampilkan semua pelanggan                   | `queryList()`               |
| Mencari pelanggan berdasarkan ID              | `queryOne()`                |
| Mencari meja berdasarkan kapasitas            | `queryList()` dengan Binder |
| Menambahkan pelanggan                         | `executeUpdate()`           |
| Mengubah kapasitas meja                       | `executeUpdate()`           |
| Menghapus pelanggan                           | `executeUpdate()`           |
| Mengubah satu baris hasil query menjadi model | `mapRow()`                  |

Cara mudah mengingat:

- **`queryList()` = mengambil banyak data.**
- **`queryOne()` = mengambil satu data.**
- **`executeUpdate()` = mengubah isi database.**
- **`Binder` = mengisi tanda tanya pada SQL.**
- **`mapRow()` = mengubah hasil database menjadi objek Java.**
- **`getConnection()` = meminta sambungan ke database.**

## 8. Catatan penting: transaksi reservasi berbeda dari CRUD biasa

`queryList()`, `queryOne()`, dan `executeUpdate()` membuka koneksi sendiri dan menutupnya setelah selesai. Ini praktis untuk operasi CRUD yang berdiri sendiri.

Pembuatan reservasi membutuhkan beberapa langkah yang harus berhasil atau gagal bersama-sama. Contohnya:

1. Memulai transaksi.
2. Mengunci baris meja yang akan dipesan.
3. Memeriksa apakah jadwal bentrok.
4. Menyimpan reservasi jika jadwal tersedia.
5. Melakukan commit jika berhasil atau rollback jika gagal.

Semua langkah harus menggunakan objek `Connection` yang sama. Jika setiap langkah memanggil helper biasa secara terpisah, setiap helper dapat membuka koneksi yang berbeda sehingga tidak berada dalam satu transaksi yang sama.

Karena itu, proses transaksi dikelola oleh `ReservasiService` dengan satu koneksi yang dibagikan ke seluruh query selama transaksi berlangsung. Koordinasikan kebutuhan ini dengan anggota yang mengerjakan repository dan service reservasi.

## 9. Pertanyaan untuk mengecek pemahaman

1. Jika ingin menampilkan seluruh meja, helper apa yang digunakan? **Jawaban: `queryList()`.**
2. Jika ingin mencari pelanggan berdasarkan ID, helper apa yang digunakan? **Jawaban: `queryOne()`.**
3. Jika ingin mengubah status reservasi, helper apa yang digunakan untuk query UPDATE biasa? **Jawaban: `executeUpdate()`.**
4. Mengapa setiap repository perlu membuat `mapRow()` sendiri? **Jawaban: karena kolom dan model setiap tabel berbeda.**
5. Apa perbedaan `CrudRepository` dan `BaseRepository`? **Jawaban: Interface menentukan kontrak operasi, sedangkan Abstract Class menyediakan helper JDBC yang dipakai bersama.**
6. Mengapa proses transaksi reservasi tidak boleh memanggil helper biasa secara terpisah untuk tiap langkah? **Jawaban: karena setiap helper membuka koneksi sendiri, sedangkan transaksi harus memakai satu koneksi yang sama.**

---

**Inti yang perlu diingat:** `BaseRepository` dibuat agar setiap repository tidak perlu menulis ulang proses JDBC yang sama. Repository konkret tetap bertanggung jawab terhadap SQL dan model dari tabelnya sendiri.
