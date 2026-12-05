package com.Restoran.frontend.Panel;

import com.Restoran.backend.Controller.PelangganController;
import com.Restoran.backend.Model.Pelanggan;
import com.Restoran.frontend.Dialog.FormPelanggan;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PelangganPanel extends JPanel {
    private final PelangganController controller;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nama", "Telepon", "Email", "Dibuat"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public PelangganPanel(PelangganController controller) {
        if (controller == null) throw new IllegalArgumentException("Controller tidak boleh null.");
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        add(new JLabel("Data Pelanggan"), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JButton tambah = new JButton("Tambah");
        JButton ubah = new JButton("Edit");
        JButton hapus = new JButton("Hapus");
        JButton muat = new JButton("Muat Ulang");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(tambah); actions.add(ubah); actions.add(hapus); actions.add(muat);
        add(actions, BorderLayout.SOUTH);
        tambah.addActionListener(e -> tambahPelanggan());
        ubah.addActionListener(e -> ubahPelanggan());
        hapus.addActionListener(e -> hapusPelanggan());
        muat.addActionListener(e -> muatData());
        muatData();
    }

    public final void muatData() {
        try {
            List<Pelanggan> daftar = controller.getAll();
            tableModel.setRowCount(0);
            for (Pelanggan p : daftar) tableModel.addRow(new Object[]{
                    p.getId(), p.getNama(), p.getTelepon(), p.getEmail(), p.getDibuat()});
        } catch (SQLException ex) { tampilError("Gagal memuat pelanggan", ex); }
    }

    private void tambahPelanggan() {
        FormPelanggan form = new FormPelanggan(SwingUtilities.getWindowAncestor(this), null);
        form.setVisible(true);
        if (!form.isSubmitted()) return;
        try { controller.tambah(form.getNama(), form.getTelepon(), form.getEmail()); muatData(); }
        catch (SQLException | IllegalArgumentException ex) { tampilError("Gagal menambah pelanggan", ex); }
    }

    private void ubahPelanggan() {
        Pelanggan p = pilihan();
        if (p == null) return;
        FormPelanggan form = new FormPelanggan(SwingUtilities.getWindowAncestor(this), p);
        form.setVisible(true);
        if (!form.isSubmitted()) return;
        try { controller.ubah(p.getId(), form.getNama(), form.getTelepon(), form.getEmail()); muatData(); }
        catch (SQLException | IllegalArgumentException ex) { tampilError("Gagal mengubah pelanggan", ex); }
    }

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
    }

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
    }

    private void tampilError(String pesan, Exception ex) {
        JOptionPane.showMessageDialog(this, pesan + ": " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
