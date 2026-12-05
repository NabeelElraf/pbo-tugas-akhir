DROP DATABASE IF EXISTS reservasi_resto;
CREATE DATABASE reservasi_resto
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE reservasi_resto;

CREATE TABLE pelanggan (
    id      INT          NOT NULL AUTO_INCREMENT,
    nama    VARCHAR(80)  NOT NULL,
    telepon VARCHAR(20)  NOT NULL,
    email   VARCHAR(120) NULL,
    dibuat  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pelanggan_telepon (telepon)
) ENGINE = InnoDB;

CREATE TABLE meja (
    id          INT           NOT NULL AUTO_INCREMENT,
    nomor       VARCHAR(8)    NOT NULL,
    kapasitas   INT           NOT NULL,
    tipe        ENUM('Reguler', 'VIP', 'Outdoor') NOT NULL,
    biaya_dasar DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (id),
    UNIQUE KEY uk_meja_nomor (nomor),
    CONSTRAINT ck_meja_kapasitas   CHECK (kapasitas > 0),
    CONSTRAINT ck_meja_biaya_dasar CHECK (biaya_dasar >= 0)
) ENGINE = InnoDB;

CREATE TABLE reservasi (
    id            INT           NOT NULL AUTO_INCREMENT,
    kode_booking  VARCHAR(20)   NOT NULL,
    pelanggan_id  INT           NOT NULL,
    meja_id       INT           NOT NULL,
    tanggal       DATE          NOT NULL,
    jam_mulai     TIME          NOT NULL,
    durasi_menit  INT           NOT NULL DEFAULT 120,
    jumlah_orang  INT           NOT NULL,
    status        ENUM('Baru', 'Dikonfirmasi', 'Selesai', 'Batal')
                                NOT NULL DEFAULT 'Baru',
    biaya_layanan DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    catatan       VARCHAR(255)  NOT NULL DEFAULT '',
    dibuat        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diubah        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_reservasi_kode (kode_booking),
    KEY idx_reservasi_meja_tanggal (meja_id, tanggal, status),
    KEY idx_reservasi_tanggal (tanggal),
    KEY idx_reservasi_pelanggan (pelanggan_id),
    CONSTRAINT fk_reservasi_pelanggan FOREIGN KEY (pelanggan_id)
        REFERENCES pelanggan (id),
    CONSTRAINT fk_reservasi_meja FOREIGN KEY (meja_id)
        REFERENCES meja (id),
    CONSTRAINT ck_reservasi_durasi CHECK (durasi_menit > 0),
    CONSTRAINT ck_reservasi_orang  CHECK (jumlah_orang > 0),
    CONSTRAINT ck_reservasi_biaya  CHECK (biaya_layanan >= 0),
    CONSTRAINT ck_reservasi_jam    CHECK (jam_mulai >= '11:00:00'
                                      AND jam_mulai < '22:00:00'),
    CONSTRAINT ck_reservasi_selesai CHECK (
        ADDTIME(jam_mulai, SEC_TO_TIME(durasi_menit * 60)) <= '22:00:00'
    )
) ENGINE = InnoDB;

SELECT 'Skema reservasi_resto siap.' AS status,
       (SELECT COUNT(*) FROM pelanggan) AS jumlah_pelanggan,
       (SELECT COUNT(*) FROM meja)      AS jumlah_meja,
       (SELECT COUNT(*) FROM reservasi) AS jumlah_reservasi;
