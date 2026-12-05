
USE reservasi_resto;

DELETE FROM reservasi;
DELETE FROM pelanggan;
DELETE FROM meja;
ALTER TABLE reservasi AUTO_INCREMENT = 1;
ALTER TABLE pelanggan AUTO_INCREMENT = 1;
ALTER TABLE meja      AUTO_INCREMENT = 1;


INSERT INTO meja (id, nomor, kapasitas, tipe, biaya_dasar) VALUES
    (1, 'M01',  4, 'Reguler',     0.00),
    (2, 'M02',  4, 'Reguler',     0.00),
    (3, 'M03',  2, 'Reguler',     0.00),
    (4, 'M04',  6, 'Reguler',     0.00),
    (5, 'M05',  8, 'VIP',     50000.00),
    (6, 'M06', 10, 'VIP',     50000.00),
    (7, 'M07',  4, 'Outdoor', 15000.00),
    (8, 'M08',  6, 'Outdoor', 15000.00);


INSERT INTO pelanggan (id, nama, telepon, email) VALUES
    ( 1, 'Budi Santoso',    '081234567001', 'budi.santoso@example.com'),
    ( 2, 'Siti Rahayu',     '081234567002', 'siti.rahayu@example.com'),
    ( 3, 'Andi Pratama',    '081234567003', 'andi.pratama@example.com'),
    ( 4, 'Dewi Lestari',    '081234567004', 'dewi.lestari@example.com'),
    ( 5, 'Rudi Hartono',    '081234567005', 'rudi.hartono@example.com'),
    ( 6, 'Agus Wijaya',     '081234567006', 'agus.wijaya@example.com'),
    ( 7, 'Rina Marlina',    '081234567007', 'rina.marlina@example.com'),
    ( 8, 'Hendra Gunawan',  '081234567008', 'hendra.gunawan@example.com'),
    ( 9, 'Maya Sari',       '081234567009', 'maya.sari@example.com'),
    (10, 'Fitri Handayani', '081234567010', 'fitri.handayani@example.com');


INSERT INTO reservasi
    (id, kode_booking, pelanggan_id, meja_id, tanggal, jam_mulai,
     durasi_menit, jumlah_orang, status, biaya_layanan, catatan) VALUES
    ( 1, 'RSV-20261201-001', 1, 1, '2026-12-01', '11:00:00', 120,  4, 'Dikonfirmasi',     0.00, 'Makan siang tim'),
    ( 2, 'RSV-20261201-002', 3, 3, '2026-12-01', '12:00:00', 120,  2, 'Selesai',           0.00, ''),
    ( 3, 'RSV-20261201-003', 2, 5, '2026-12-01', '19:00:00', 120,  8, 'Dikonfirmasi', 50000.00, 'Ulang tahun'),
    ( 4, 'RSV-20261202-001', 4, 2, '2026-12-02', '18:00:00', 120,  4, 'Selesai',           0.00, ''),
    ( 5, 'RSV-20261202-002', 5, 7, '2026-12-02', '19:00:00', 120,  4, 'Dikonfirmasi', 60000.00, 'Area terbuka'),
    ( 6, 'RSV-20261202-003', 6, 6, '2026-12-02', '20:00:00', 120, 10, 'Baru',         50000.00, 'Rapat keluarga besar'),
    ( 7, 'RSV-20261203-001', 1, 1, '2026-12-03', '12:00:00', 120,  3, 'Selesai',           0.00, ''),
    ( 8, 'RSV-20261203-002', 2, 5, '2026-12-03', '19:00:00', 120,  6, 'Batal',        50000.00, 'Dibatalkan pelanggan'),
    ( 9, 'RSV-20261205-001', 7, 4, '2026-12-05', '18:30:00', 120,  6, 'Dikonfirmasi',     0.00, ''),
    (10, 'RSV-20261205-002', 8, 8, '2026-12-05', '19:00:00', 120,  6, 'Dikonfirmasi', 90000.00, ''),
    (11, 'RSV-20261206-001', 4, 2, '2026-12-06', '11:00:00', 120,  4, 'Baru',             0.00, ''),
    (12, 'RSV-20261206-002', 6, 6, '2026-12-06', '19:00:00', 120,  8, 'Dikonfirmasi', 50000.00, ''),
    (13, 'RSV-20261208-001', 3, 3, '2026-12-08', '19:00:00', 120,  2, 'Dikonfirmasi',     0.00, ''),
    (14, 'RSV-20261208-002', 9, 5, '2026-12-08', '20:00:00', 120,  8, 'Baru',         50000.00, ''),
    (15, 'RSV-20261210-001', 1, 1, '2026-12-10', '19:00:00', 120,  4, 'Dikonfirmasi',     0.00, ''),
    (16, 'RSV-20261210-002', 5, 8, '2026-12-10', '18:00:00', 120,  4, 'Selesai',      60000.00, '');


