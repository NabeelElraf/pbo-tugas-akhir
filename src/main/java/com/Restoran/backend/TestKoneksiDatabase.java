package com.Restoran.backend;

import java.sql.Connection;
import java.sql.SQLException;

public class TestKoneksiDatabase {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("   TEST KONEKSI DATABASE RESTO  ");
        System.out.println("================================");

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection.isValid(3)) {

                System.out.println("STATUS   : BERHASIL");
                System.out.println("DATABASE : " + connection.getCatalog());
                System.out.println("URL      : " + connection.getMetaData().getURL());
                System.out.println("PESAN    : Database berhasil terhubung!");

            } else {

                System.out.println("STATUS : KONEKSI TIDAK VALID");
            }

        } catch (SQLException e) {

            System.out.println("STATUS : KONEKSI GAGAL");
            System.out.println("ERROR  : " + e.getMessage());

            System.out.println("\nPeriksa kembali:");
            System.out.println("1. Apakah MySQL sudah berjalan?");
            System.out.println("2. Apakah port MySQL sudah benar?");
            System.out.println("3. Apakah database reservasi_resto sudah dibuat?");
            System.out.println("4. Apakah username dan password sudah benar?");
        }
    }
}
