package com.Restoran;

import com.Restoran.backend.DatabaseConnection;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        try (Connection ignored = DatabaseConnection.getConnection()) {

        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(null,
                    "Aplikasi tidak dapat terhubung ke database.\n\n" + exception.getMessage()
                            + "\n\nPeriksa MySQL, database reservasi_resto, dan konfigurasi pada DatabaseConnection.",
                    "Koneksi Database Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> new com.Restoran.frontend.MainFrame().setVisible(true));
    }
}