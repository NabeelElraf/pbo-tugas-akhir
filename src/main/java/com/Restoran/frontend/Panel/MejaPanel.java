package com.Restoran.frontend.Panel;

import com.Restoran.backend.Controller.MejaController;
import com.Restoran.backend.Model.Meja;
import com.Restoran.frontend.Dialog.FormMeja;

import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.*;

/** Halaman modul Meja, siap dipasang di CardLayout: cards.add(new MejaPanel(), "MEJA"); */
public class MejaPanel extends JPanel {

    private static final String SEMUA_TIPE = "Semua Tipe";
    private static final String[] KOLOM = {"ID", "Nomor Meja", "Kapasitas", "Tipe", "Biaya Dasar"};

    private final MejaController controller;
    private final JComboBox<String> cmbFilter = new JComboBox<>();
    private final JLabel lblJumlah = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 || c == 2 ? Integer.class : c == 4 ? Double.class : String.class;
        }
    };
    private final JTable table = new JTable(tableModel);

    public MejaPanel() {
        this(new MejaController());
    }

    public MejaPanel(MejaController controller) {
        this.controller = controller;
        initKomponen();
        refreshData();
    }

    private void initKomponen() {
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setBackground(new Color(247, 249, 252));    

        JLabel judul = new JLabel("Data Meja");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 25f));
        judul.setForeground(new Color(27, 42, 65));

        cmbFilter.addItem(SEMUA_TIPE);
        controller.ambilDaftarTipe().forEach(cmbFilter::addItem);
        cmbFilter.setPreferredSize(new Dimension(140, cmbFilter.getPreferredSize().height));
        cmbFilter.addActionListener(e -> refreshData());

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filter.add(new JLabel("Filter Tipe:"));
        filter.add(cmbFilter);

        JLabel subjudul = new JLabel("Kelola daftar meja, kapasitas, dan tarif dasar restoran");
        subjudul.setForeground(new Color(107, 119, 140));

        JPanel teksJudul = new JPanel(new GridLayout(2, 1, 0, 2));
        teksJudul.setOpaque(false);
        teksJudul.add(judul);
        teksJudul.add(subjudul);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(teksJudul, BorderLayout.WEST);
        header.add(filter, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(tengah);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(2).setCellRenderer(tengah);
        table.getColumnModel().getColumn(4).setCellRenderer(new RupiahRenderer());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editMeja();
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnTambah = new JButton("Tambah Meja");
        JButton btnEdit = new JButton("Edit Meja");
        JButton btnHapus = new JButton("Hapus Meja");
        JButton btnRefresh = new JButton("Muat Ulang");
        btnTambah.addActionListener(e -> tambahMeja());
        btnEdit.addActionListener(e -> editMeja());
        btnHapus.addActionListener(e -> hapusMeja());
        btnRefresh.addActionListener(e -> refreshData());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.add(btnTambah);
        tombol.add(btnEdit);
        tombol.add(btnHapus);
        tombol.add(btnRefresh);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(tombol, BorderLayout.WEST);
        bawah.add(lblJumlah, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);
    }

    /** Memuat ulang tabel sesuai filter tipe. Panggil saat kartu ditampilkan. */
    public void refreshData() {
        try {
            String tipe = (String) cmbFilter.getSelectedItem();
            List<Meja> data = SEMUA_TIPE.equals(tipe)
                    ? controller.ambilSemuaMeja() : controller.ambilMejaByTipe(tipe);
            tableModel.setRowCount(0);
            for (Meja m : data) {
                tableModel.addRow(new Object[]{m.getId(), m.getNomor(), m.getKapasitas(),
                        m.getTipe(), m.getBiayaDasar()});
            }
            lblJumlah.setText("Total: " + data.size() + " meja");
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private void tambahMeja() {
        bukaForm(null);
    }

    private void editMeja() {
        int baris = barisTerpilih("Pilih meja yang ingin diedit terlebih dahulu.");
        if (baris < 0) {
            return;
        }
        try {
            int id = (Integer) tableModel.getValueAt(baris, 0);
            controller.ambilMejaById(id).ifPresentOrElse(this::bukaForm, () -> {
                JOptionPane.showMessageDialog(this, "Data meja tidak ditemukan. Mungkin sudah dihapus.",
                        "Data Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                refreshData();
            });
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private void hapusMeja() {
        int baris = barisTerpilih("Pilih meja yang ingin dihapus terlebih dahulu.");
        if (baris < 0) {
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus meja \"" + tableModel.getValueAt(baris, 1) + "\"?\nTindakan ini tidak dapat dibatalkan.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.hapusMeja((Integer) tableModel.getValueAt(baris, 0));
            JOptionPane.showMessageDialog(this, "Data meja berhasil dihapus.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private void bukaForm(Meja meja) {
        FormMeja form = new FormMeja(SwingUtilities.getWindowAncestor(this), controller, meja);
        form.setVisible(true);
        if (form.isTersimpan()) {
            refreshData();
        }
    }

    /** Mengembalikan indeks baris model yang terpilih, atau -1 jika belum ada. */
    private int barisTerpilih(String pesanJikaKosong) {
        int baris = table.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, pesanJikaKosong,
                    "Belum Ada Pilihan", JOptionPane.INFORMATION_MESSAGE);
            return -1;
        }
        return table.convertRowIndexToModel(baris);
    }

    private void tampilkanError(RuntimeException ex) {
        boolean peringatan = ex instanceof IllegalArgumentException;
        JOptionPane.showMessageDialog(this, ex.getMessage(), peringatan ? "Peringatan" : "Kesalahan",
                peringatan ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private static class RupiahRenderer extends DefaultTableCellRenderer {
        private final NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        RupiahRenderer() {
            format.setMinimumFractionDigits(0);
            format.setMaximumFractionDigits(2);
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            setText(value instanceof Number ? format.format(((Number) value).doubleValue()) : "");
        }
    }
}
