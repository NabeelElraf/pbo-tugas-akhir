package com.Restoran.frontend.Panel;

import com.Restoran.backend.Controller.PelangganController;
import com.Restoran.backend.Model.Pelanggan;
import com.Restoran.frontend.Dialog.FormPelanggan;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class PelangganPanel extends JPanel {
    private static final Color BACKGROUND = new Color(247, 249, 252);
    private static final Color NAVY = new Color(25, 42, 86);

    private final PelangganController controller;
    private final JLabel totalLabel = new JLabel("Total: 0 pelanggan");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nama", "Telepon", "Email", "Dibuat"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public PelangganPanel(PelangganController controller) { //Constructor untuk menerima Controller.
        if (controller == null) throw new IllegalArgumentException("Controller tidak boleh null.");
        this.controller = controller;
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setBackground(BACKGROUND);
        JLabel title = new JLabel("Data Pelanggan");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 25f));
        title.setForeground(NAVY);
        JLabel subtitle = new JLabel("Kelola informasi pelanggan restoran.");
        subtitle.setForeground(new Color(105, 116, 133));
        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        heading.add(title); heading.add(Box.createVerticalStrut(5)); heading.add(subtitle);
        add(heading, BorderLayout.NORTH);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 228, 236)));
        add(scrollPane, BorderLayout.CENTER);
        JButton tambah = new JButton("Tambah Pelanggan");
        JButton ubah = new JButton("Edit Pelanggan");
        JButton hapus = new JButton("Hapus Pelanggan");
        JButton muat = new JButton("Muat Ulang");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(tambah); actions.add(ubah); actions.add(hapus); actions.add(muat);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(actions, BorderLayout.WEST); footer.add(totalLabel, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
        tambah.addActionListener(e -> tambahPelanggan());
        ubah.addActionListener(e -> ubahPelanggan());
        hapus.addActionListener(e -> hapusPelanggan());
        muat.addActionListener(e -> muatData());
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) ubahPelanggan();
            }
        });
        muatData();
    }

    public final void muatData() {
        try {
            List<Pelanggan> daftar = controller.getAll();
            tableModel.setRowCount(0);
            for (Pelanggan p : daftar) tableModel.addRow(new Object[]{
                    p.getId(), p.getNama(), p.getTelepon(), p.getEmail(), p.getDibuat()});
            totalLabel.setText("Total: " + daftar.size() + " pelanggan");
        } catch (SQLException ex) { tampilError("Gagal memuat pelanggan", ex); }
    }// Meminta daftar pelanggan lewat Controller, mengosongkan baris tabel lama, menambahkan baris baru, lalu memperbarui label jumlah pelanggan

    private void tambahPelanggan() {
        FormPelanggan form = new FormPelanggan(SwingUtilities.getWindowAncestor(this), null);
        form.setVisible(true);
        if (!form.isSubmitted()) return;
        try { controller.tambah(form.getNama(), form.getTelepon(), form.getEmail()); muatData(); }
        catch (SQLException | IllegalArgumentException ex) { tampilError("Gagal menambah pelanggan", ex); }
    }//Membuka FormPelanggan kosong. Jika pengguna menekan Simpan, Panel mengambil nilainya, memanggil controller.tambah(...), lalu memuat ulang data.

    private void ubahPelanggan() {
        Pelanggan p = pilihan();
        if (p == null) return;
        FormPelanggan form = new FormPelanggan(SwingUtilities.getWindowAncestor(this), p);
        form.setVisible(true);
        if (!form.isSubmitted()) return;
        try { controller.ubah(p.getId(), form.getNama(), form.getTelepon(), form.getEmail()); muatData(); }
        catch (SQLException | IllegalArgumentException ex) { tampilError("Gagal mengubah pelanggan", ex); }
    }//Memanggil pilihan() untuk mendapatkan pelanggan yang dipilih. Jika ada, membuka form berisi data lama. Jika disimpan, Panel memanggil controller.ubah(...), lalu memuat ulang data.

    private void hapusPelanggan() {
        Pelanggan p = pilihan();
        if (p == null) return;
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus pelanggan " + p.getNama() + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;
        try { controller.hapus(p.getId()); muatData(); }
        catch (SQLException ex) {
            tampilError("Gagal menghapus pelanggan. Pastikan pelanggan tidak memiliki reservasi", ex);
        } catch (IllegalArgumentException ex) { tampilError("Gagal menghapus pelanggan", ex); }
    }//Memanggil pilihan(), menampilkan konfirmasi, dan hanya menghapus jika pengguna memilih Ya. Setelah berhasil, Panel memuat ulang data. Jika gagal, Panel menampilkan pesan kesalahan.

    private Pelanggan pilihan() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan pada tabel terlebih dahulu.");
            return null;
        }
        int row = table.convertRowIndexToModel(selected);
        return new Pelanggan((Integer) tableModel.getValueAt(row, 0),
                (String) tableModel.getValueAt(row, 1), (String) tableModel.getValueAt(row, 2),
                (String) tableModel.getValueAt(row, 3), null);
    }//Membaca baris pelanggan yang dipilih. Jika tidak ada baris yang dipilih, menampilkan pesan dan mengembalikan null.

    private void tampilError(String pesan, Exception ex) {
        int tipe = ex instanceof IllegalArgumentException
                ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE;
        JOptionPane.showMessageDialog(this, pesan + ": " + ex.getMessage(), "Kesalahan", tipe);
    }//Menampilkan pesan kesalahan. Jika exception-nya IllegalArgumentException, dialog memakai tipe warning; exception lainnya memakai tipe error.
}
