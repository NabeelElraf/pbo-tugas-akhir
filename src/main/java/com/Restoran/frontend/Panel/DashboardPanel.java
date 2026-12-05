package com.Restoran.frontend.Panel;

import com.Restoran.backend.Controller.DashboardController;
import com.Restoran.backend.Model.DashboardRingkasan;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private static final Color NAVY = new Color(27, 42, 65);
    private static final Color BLUE = new Color(40, 105, 180);
    private static final Color GREEN = new Color(44, 145, 112);
    private static final Color RED = new Color(190, 74, 74);
    private static final Color SLATE = new Color(120, 133, 150);
    private static final Color MUTED_TEXT = new Color(105, 118, 135);
    private static final Color CAPTION = new Color(100, 113, 130);
    private static final Color PAGE_BG = new Color(247, 249, 252);
    private static final Color CARD_LINE = new Color(228, 233, 240);

    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm");
    private static final DecimalFormat RUPIAH;

    static {
        DecimalFormatSymbols simbol = DecimalFormatSymbols.getInstance(new Locale("id", "ID"));
        RUPIAH = new DecimalFormat("#,##0", simbol);
    }

    private final DashboardController controller;

    private final JLabel pelangganValue = new JLabel("-");
    private final JLabel mejaValue = new JLabel("-");
    private final JLabel reservasiValue = new JLabel("-");
    private final JLabel tersediaValue = new JLabel("-");
    private final JLabel biayaValue = new JLabel("-");
    private final JLabel hariIniTitle = new JLabel("Reservasi hari ini");
    private final JLabel statusLabel = new JLabel("Ringkasan data aplikasi");
    private final Map<String, JLabel> statusValues = new LinkedHashMap<>();
    private final JButton refreshButton = new JButton("Muat ulang");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Kode", "Pelanggan", "Meja", "Jam", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JScrollPane tableScroll = new JScrollPane(table);
    private final JPanel tableHost = new JPanel(new BorderLayout());

    public DashboardPanel(DashboardController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller tidak boleh null.");
        }
        this.controller = controller;
        buildUi();
        muatData();
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setBackground(PAGE_BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);

        statusLabel.setForeground(RED);
        statusLabel.setVisible(false);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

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
        header.add(heading, BorderLayout.WEST);

        refreshButton.setFont(refreshButton.getFont().deriveFont(Font.BOLD, 12f));
        refreshButton.setForeground(NAVY);
        refreshButton.setBackground(Color.WHITE);
        refreshButton.setOpaque(true);
        refreshButton.setContentAreaFilled(true);
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_LINE),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        refreshButton.addActionListener(event -> muatData());

        JPanel action = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        action.setOpaque(false);
        action.add(refreshButton);
        header.add(action, BorderLayout.EAST);

        return header;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        content.add(buildStatsRow(), BorderLayout.NORTH);
        content.add(buildBody(), BorderLayout.CENTER);
        return content;
    }

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.add(statCard("Total pelanggan", pelangganValue));
        row.add(statCard("Total meja", mejaValue));
        row.add(statCard("Total reservasi", reservasiValue));
        row.add(statCard("Meja tersedia hari ini", tersediaValue));
        return row;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.add(buildTableCard(), BorderLayout.CENTER);
        body.add(buildStatusCard(), BorderLayout.EAST);
        return body;
    }

    private JPanel statCard(String captionText, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_LINE),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JLabel caption = new JLabel(captionText);
        caption.setForeground(CAPTION);
        caption.setFont(caption.getFont().deriveFont(12f));

        value.setFont(value.getFont().deriveFont(Font.BOLD, 30f));
        value.setForeground(NAVY);

        card.add(caption, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_LINE),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        hariIniTitle.setFont(hariIniTitle.getFont().deriveFont(Font.BOLD, 15f));
        hariIniTitle.setForeground(NAVY);
        card.add(hariIniTitle, BorderLayout.NORTH);

        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD, 12f));
        table.getTableHeader().setForeground(CAPTION);

        table.getColumnModel().getColumn(0).setPreferredWidth(125);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(50);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);

        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(
                        source, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    cell.setForeground(statusColor(value == null ? "" : value.toString()));
                }
                return cell;
            }
        });

        tableScroll.setBorder(BorderFactory.createLineBorder(CARD_LINE));
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableHost.setOpaque(false);

        card.add(tableHost, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatusCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(250, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_LINE),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        JLabel title = new JLabel("Status reservasi");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        title.setForeground(NAVY);
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(12));

        for (String status : new String[]{"Baru", "Dikonfirmasi", "Selesai", "Batal"}) {
            JLabel jumlah = new JLabel("0");
            jumlah.setFont(jumlah.getFont().deriveFont(Font.BOLD, 13f));
            jumlah.setForeground(NAVY);
            statusValues.put(status, jumlah);
            card.add(statusRow(status, jumlah));
            card.add(Box.createVerticalStrut(8));
        }

        card.add(Box.createVerticalStrut(6));
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(CARD_LINE);
        card.add(separator);
        card.add(Box.createVerticalStrut(12));

        JLabel biayaCaption = new JLabel("Biaya layanan terkumpul");
        biayaCaption.setFont(biayaCaption.getFont().deriveFont(11f));
        biayaCaption.setForeground(CAPTION);
        biayaCaption.setAlignmentX(LEFT_ALIGNMENT);
        card.add(biayaCaption);
        card.add(Box.createVerticalStrut(4));

        biayaValue.setFont(biayaValue.getFont().deriveFont(Font.BOLD, 19f));
        biayaValue.setForeground(NAVY);
        biayaValue.setAlignmentX(LEFT_ALIGNMENT);
        card.add(biayaValue);
        card.add(Box.createVerticalStrut(2));

        JLabel biayaNote = new JLabel("di luar reservasi batal");
        biayaNote.setFont(biayaNote.getFont().deriveFont(10f));
        biayaNote.setForeground(new Color(150, 160, 174));
        biayaNote.setAlignmentX(LEFT_ALIGNMENT);
        card.add(biayaNote);

        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel statusRow(String status, JLabel jumlah) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JLabel nama = new JLabel("\u25CF  " + status);
        nama.setForeground(statusColor(status));
        nama.setFont(nama.getFont().deriveFont(12f));

        jumlah.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(nama, BorderLayout.WEST);
        row.add(jumlah, BorderLayout.EAST);
        return row;
    }

    private static Color statusColor(String status) {
        if ("Baru".equals(status)) {
            return BLUE;
        }
        if ("Dikonfirmasi".equals(status)) {
            return GREEN;
        }
        if ("Selesai".equals(status)) {
            return SLATE;
        }
        if ("Batal".equals(status)) {
            return RED;
        }
        return MUTED_TEXT;
    }

    public void muatData() {
        refreshButton.setEnabled(false);
        try {
            DashboardRingkasan ringkasan = controller.muat();

            pelangganValue.setText(String.valueOf(ringkasan.getTotalPelanggan()));
            mejaValue.setText(String.valueOf(ringkasan.getTotalMeja()));
            reservasiValue.setText(String.valueOf(ringkasan.getTotalReservasi()));
            tersediaValue.setText(String.valueOf(ringkasan.getMejaTersediaHariIni()));

            hariIniTitle.setText("Reservasi hari ini (" + ringkasan.getJumlahReservasiHariIni() + ")");

            for (Map.Entry<String, JLabel> entry : statusValues.entrySet()) {
                Integer jumlah = ringkasan.getJumlahPerStatus().get(entry.getKey());
                entry.getValue().setText(String.valueOf(jumlah == null ? 0 : jumlah));
            }

            biayaValue.setText("Rp " + RUPIAH.format(ringkasan.getTotalBiayaLayanan()));

            isiTabel(ringkasan.getReservasiHariIni());
            statusLabel.setVisible(false);
        } catch (SQLException | RuntimeException exception) {
            statusLabel.setText("Gagal memuat ringkasan: " + exception.getMessage());
            statusLabel.setVisible(true);
        } finally {
            refreshButton.setEnabled(true);
        }
    }

    private void isiTabel(List<DashboardRingkasan.BarisReservasi> baris) {
        tableModel.setRowCount(0);
        for (DashboardRingkasan.BarisReservasi satu : baris) {
            tableModel.addRow(new Object[]{
                    satu.getKodeBooking(),
                    satu.getNamaPelanggan(),
                    satu.getNomorMeja(),
                    rentangJam(satu.getJamMulai(), satu.getJamSelesai()),
                    satu.getStatus()
            });
        }

        tableHost.removeAll();
        if (baris.isEmpty()) {
            JLabel kosong = new JLabel("Belum ada reservasi untuk hari ini.");
            kosong.setForeground(MUTED_TEXT);
            kosong.setBorder(BorderFactory.createEmptyBorder(28, 2, 28, 2));
            tableHost.add(kosong, BorderLayout.CENTER);
        } else {
            tableHost.add(tableScroll, BorderLayout.CENTER);
        }
        tableHost.revalidate();
        tableHost.repaint();
    }

    private static String rentangJam(LocalTime mulai, LocalTime selesai) {
        if (mulai == null) {
            return "-";
        }
        if (selesai == null) {
            return JAM.format(mulai);
        }
        return JAM.format(mulai) + "-" + JAM.format(selesai);
    }
}
