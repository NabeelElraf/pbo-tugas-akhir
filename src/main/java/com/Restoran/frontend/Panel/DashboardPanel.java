package com.Restoran.frontend.Panel;

import com.Restoran.backend.Controller.MejaController;
import com.Restoran.backend.Controller.PelangganController;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;

public class DashboardPanel extends JPanel {
    private static final Color NAVY = new Color(27, 42, 65);
    private static final Color BLUE = new Color(40, 105, 180);
    private static final Color GREEN = new Color(44, 145, 112);
    private static final Color MUTED_TEXT = new Color(105, 118, 135);

    private final PelangganController pelangganController;
    private final MejaController mejaController;
    private final JLabel pelangganValue = new JLabel("-");
    private final JLabel mejaValue = new JLabel("-");
    private final JLabel statusLabel = new JLabel("Ringkasan data aplikasi");

    public DashboardPanel(PelangganController pelangganController, MejaController mejaController) {
        this.pelangganController = pelangganController;
        this.mejaController = mejaController;
        buildUi();
        muatData();
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setBackground(new Color(247, 249, 252));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        JLabel title = new JLabel("Dashboard");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 25f));
        title.setForeground(NAVY);
        JLabel subtitle = new JLabel("Ringkasan pengelolaan reservasi restoran");
        subtitle.setForeground(MUTED_TEXT);
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);
        add(heading, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 2, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total pelanggan", pelangganValue, BLUE));
        stats.add(statCard("Total meja", mejaValue, GREEN));

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(guideCard(), BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(body, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        statusLabel.setForeground(MUTED_TEXT);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel statCard(String captionText, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(228, 233, 240)),
                        BorderFactory.createEmptyBorder(18, 18, 18, 18)
                )
        ));
        JLabel caption = new JLabel(captionText);
        caption.setForeground(new Color(100, 113, 130));
        value.setFont(value.getFont().deriveFont(Font.BOLD, 30f));
        value.setForeground(NAVY);
        value.setHorizontalAlignment(SwingConstants.LEFT);
        card.add(caption, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel guideCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(228, 233, 240)),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel title = new JLabel("Alur penggunaan");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        title.setForeground(NAVY);
        title.setAlignmentX(LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(10));
        String[] langkah = {
                "1. Kelola data pelanggan pada menu Pelanggan.",
                "2. Kelola data meja beserta tipe dan biaya dasarnya pada menu Meja.",
                "3. Modul Reservasi menghubungkan pelanggan dan meja sesuai jadwal."
        };
        for (String teks : langkah) {
            JLabel baris = new JLabel(teks);
            baris.setForeground(new Color(95, 108, 125));
            baris.setAlignmentX(LEFT_ALIGNMENT);
            card.add(baris);
            card.add(Box.createVerticalStrut(6));
        }
        return card;
    }

    public void muatData() {
        try {
            pelangganValue.setText(String.valueOf(pelangganController.getAll().size()));
            mejaValue.setText(String.valueOf(mejaController.ambilSemuaMeja().size()));
            statusLabel.setText("Data berhasil dimuat.");
        } catch (SQLException | RuntimeException exception) {

            statusLabel.setText("Gagal memuat ringkasan: " + exception.getMessage());
        }
    }
}