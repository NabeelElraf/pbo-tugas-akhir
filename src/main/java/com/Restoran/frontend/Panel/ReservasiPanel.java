package com.Restoran.frontend.Panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.Restoran.backend.Controller.ReservasiController;
import com.Restoran.backend.Model.Reservasi;
import com.Restoran.frontend.Dialog.FormReservasi;

public class ReservasiPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm");

    private final ReservasiController controller;
    private final JTextField txtCariNama = new JTextField(16);
    private final JTextField txtCariTanggal = new JTextField(10);
    private final JLabel lblJumlah = new JLabel("Total: 0 reservasi");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[] { "ID", "Kode Booking", "Nama Pelanggan", "Meja", "Tanggal",
                    "Jam", "Durasi", "Jumlah Orang", "Biaya Layanan", "Catatan", "Status" },
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            if (column == 0 || column == 6 || column == 7) {
                return Integer.class;
            }
            if (column == 8) {
                return Double.class;
            }
            return String.class;
        }
    };
    private final JTable table = new JTable(tableModel);

    public ReservasiPanel() {
        this(new ReservasiController());
    }

    public ReservasiPanel(ReservasiController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller tidak boleh null.");
        }
        this.controller = controller;
        initKomponen();
        refreshData();
    }

    private void initKomponen() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel judul = new JLabel("Data Reservasi");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subjudul = new JLabel("Kelola pemesanan meja restoran.");

        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.add(judul, BorderLayout.NORTH);
        heading.add(subjudul, BorderLayout.SOUTH);

        JButton btnCari = new JButton("Cari");
        JButton btnReset = new JButton("Reset");
        btnCari.addActionListener(e -> cariData());
        btnReset.addActionListener(e -> resetPencarian());
        txtCariTanggal.setToolTipText("Format tanggal: yyyy-MM-dd");
        txtCariNama.addActionListener(e -> cariData());
        txtCariTanggal.addActionListener(e -> cariData());

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filter.add(new JLabel("Nama pelanggan:"));
        filter.add(txtCariNama);
        filter.add(new JLabel("Tanggal:"));
        filter.add(txtCariTanggal);
        filter.add(btnCari);
        filter.add(btnReset);

        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.add(heading, BorderLayout.NORTH);
        header.add(filter, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(6).setMaxWidth(75);
        table.getColumnModel().getColumn(7).setMaxWidth(95);
        table.getColumnModel().getColumn(8).setCellRenderer(new RupiahRenderer());
        table.getColumnModel().getColumn(10).setCellRenderer(new StatusRenderer());
        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(tengah);
        table.getColumnModel().getColumn(6).setCellRenderer(tengah);
        table.getColumnModel().getColumn(7).setCellRenderer(tengah);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnTambah = new JButton("Tambah Reservasi");
        JButton btnEdit = new JButton("Edit Reservasi");
        JButton btnBatalkan = new JButton("Batalkan Reservasi");
        JButton btnRefresh = new JButton("Muat Ulang");
        btnTambah.addActionListener(e -> bukaForm(null));
        btnEdit.addActionListener(e -> editReservasi());
        btnBatalkan.addActionListener(e -> batalkanReservasi());
        btnRefresh.addActionListener(e -> resetPencarian());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.add(btnTambah);
        actions.add(btnEdit);
        actions.add(btnBatalkan);
        actions.add(btnRefresh);

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(actions, BorderLayout.WEST);
        footer.add(lblJumlah, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        table.getInputMap().put(javax.swing.KeyStroke.getKeyStroke("ENTER"), "editReservasi");
        table.getActionMap().put("editReservasi", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                editReservasi();
            }
        });
    }

    public void refreshData() {
        try {
            tampilkanData(controller.ambilSemua());
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private void cariData() {
        try {
            String nama = txtCariNama.getText().trim();
            String teksTanggal = txtCariTanggal.getText().trim();
            LocalDate tanggal = teksTanggal.isEmpty() ? null : LocalDate.parse(teksTanggal);
            tampilkanData(controller.cari(nama, tanggal));
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal harus yyyy-MM-dd, contoh 2026-12-07.",
                    "Format Tanggal Tidak Valid", JOptionPane.WARNING_MESSAGE);
            txtCariTanggal.requestFocusInWindow();
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private void resetPencarian() {
        txtCariNama.setText("");
        txtCariTanggal.setText("");
        refreshData();
    }

    private void tampilkanData(List<Reservasi> daftar) {
        tableModel.setRowCount(0);
        for (Reservasi r : daftar) {
            tableModel.addRow(new Object[] {
                    r.getId(),
                    r.getKodeBooking(),
                    r.getNamaPelanggan(),
                    r.getNomorMeja(),
                    r.getTanggal() == null ? "" : r.getTanggal().toString(),
                    rentangJam(r.getJamMulai(), r.getJamSelesai()),
                    r.getDurasiMenit(),
                    r.getJumlahOrang(),
                    r.getBiayaLayanan(),
                    r.getCatatan(),
                    labelStatus(r.getStatus())
            });
        }
        lblJumlah.setText("Total: " + daftar.size() + " reservasi");
    }

    private String rentangJam(LocalTime mulai, LocalTime selesai) {
        if (mulai == null || selesai == null) {
            return "-";
        }
        return mulai.format(FORMAT_JAM) + " - " + selesai.format(FORMAT_JAM);
    }

    private String labelStatus(String status) {
        return "Batal".equals(status) ? "Dibatalkan" : status;
    }

    private void editReservasi() {
        int baris = barisTerpilih();
        if (baris < 0) {
            return;
        }
        int id = (Integer) tableModel.getValueAt(baris, 0);
        try {
            controller.ambilById(id).ifPresentOrElse(reservasi -> {
                if ("Selesai".equals(reservasi.getStatus()) || "Batal".equals(reservasi.getStatus())) {
                    JOptionPane.showMessageDialog(this,
                            "Reservasi yang sudah selesai atau dibatalkan tidak dapat diedit.",
                            "Reservasi Tidak Dapat Diedit", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                bukaForm(reservasi);
            }, () -> {
                JOptionPane.showMessageDialog(this, "Data reservasi tidak ditemukan. Muat ulang tabel.",
                        "Data Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                refreshData();
            });
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private void batalkanReservasi() {
        int baris = barisTerpilih();
        if (baris < 0) {
            return;
        }
        int id = (Integer) tableModel.getValueAt(baris, 0);
        String kode = String.valueOf(tableModel.getValueAt(baris, 1));
        String status = String.valueOf(tableModel.getValueAt(baris, 10));
        if ("Dibatalkan".equals(status) || "Selesai".equals(status)) {
            JOptionPane.showMessageDialog(this,
                    "Reservasi yang sudah selesai atau dibatalkan tidak dapat dibatalkan lagi.",
                    "Reservasi Tidak Dapat Dibatalkan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Batalkan reservasi " + kode + "?\nRiwayat tetap disimpan dengan status Dibatalkan.",
                "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controller.batalkan(id);
            JOptionPane.showMessageDialog(this, "Reservasi berhasil dibatalkan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private void bukaForm(Reservasi reservasi) {
        FormReservasi form = new FormReservasi(
                SwingUtilities.getWindowAncestor(this), controller, reservasi);
        form.setVisible(true);
        if (form.isTersimpan()) {
            refreshData();
        }
    }

    private int barisTerpilih() {
        int baris = table.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu data reservasi terlebih dahulu.",
                    "Belum Ada Pilihan", JOptionPane.INFORMATION_MESSAGE);
            return -1;
        }
        return table.convertRowIndexToModel(baris);
    }

    private void tampilkanError(RuntimeException ex) {
        boolean peringatan = ex instanceof IllegalArgumentException;
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                peringatan ? "Peringatan" : "Kesalahan",
                peringatan ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private static class RupiahRenderer extends DefaultTableCellRenderer {
        private final NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        private RupiahRenderer() {
            format.setMinimumFractionDigits(0);
            format.setMaximumFractionDigits(2);
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            setText(value instanceof Number ? format.format(((Number) value).doubleValue()) : "");
        }
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        private StatusRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }
    }
}
