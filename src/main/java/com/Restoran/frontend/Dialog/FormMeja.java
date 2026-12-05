package com.Restoran.frontend.Dialog;

import com.Restoran.backend.Controller.MejaController;
import com.Restoran.backend.Model.Meja;

import java.awt.*;
import javax.swing.*;

public class FormMeja extends JDialog {

    private final MejaController controller;
    private final Meja mejaEdit;
    private final JTextField txtNomor = new JTextField(20);
    private final JTextField txtKapasitas = new JTextField(20);
    private final JComboBox<String> cmbTipe = new JComboBox<>();
    private final JTextField txtBiaya = new JTextField(20);
    private boolean tersimpan = false;

    /** mejaEdit null = mode tambah. */
    public FormMeja(Window owner, MejaController controller, Meja mejaEdit) {
        super(owner, mejaEdit == null ? "Tambah Meja" : "Edit Meja", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.mejaEdit = mejaEdit;
        controller.ambilDaftarTipe().forEach(cmbTipe::addItem);
        initKomponen();
        isiDataAwal();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public boolean isTersimpan() {
        return tersimpan;
    }

    private void initKomponen() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.anchor = GridBagConstraints.WEST;

        String[] label = {"Nomor Meja", "Kapasitas (orang)", "Tipe", "Biaya Dasar (Rp)"};
        Component[] input = {txtNomor, txtKapasitas, cmbTipe, txtBiaya};
        for (int i = 0; i < label.length; i++) {
            gbc.gridy = i;
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0;
            form.add(new JLabel(label[i]), gbc);
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1;
            form.add(input[i], gbc);
        }

        JButton btnSimpan = new JButton("Simpan");
        JButton btnBatal = new JButton("Batal");
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnSimpan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        tombol.add(btnBatal);
        tombol.add(btnSimpan);

        add(form, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
    }

    private void isiDataAwal() {
        if (mejaEdit == null) {
            return;
        }
        double biaya = mejaEdit.getBiayaDasar();
        txtNomor.setText(mejaEdit.getNomor());
        txtKapasitas.setText(String.valueOf(mejaEdit.getKapasitas()));
        cmbTipe.setSelectedItem(mejaEdit.getTipe());
        txtBiaya.setText(biaya % 1 == 0 ? String.valueOf((long) biaya) : String.valueOf(biaya));
    }

    private void simpan() {
        int kapasitas;
        double biaya;
        try {
            kapasitas = Integer.parseInt(txtKapasitas.getText().trim());
        } catch (NumberFormatException ex) {
            peringatan("Kapasitas harus berupa bilangan bulat.", txtKapasitas);
            return;
        }
        try {
            biaya = Double.parseDouble(txtBiaya.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            peringatan("Biaya dasar harus berupa angka tanpa titik ribuan (contoh: 50000).", txtBiaya);
            return;
        }

        String nomor = txtNomor.getText().trim();
        String tipe = (String) cmbTipe.getSelectedItem();
        try {
            if (mejaEdit == null) {
                controller.tambahMeja(new Meja(nomor, kapasitas, tipe, biaya));
            } else {
                controller.ubahMeja(new Meja(mejaEdit.getId(), nomor, kapasitas, tipe, biaya));
            }
            JOptionPane.showMessageDialog(this, "Data meja berhasil disimpan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            tersimpan = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void peringatan(String pesan, Component fokus) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
        fokus.requestFocusInWindow();
    }
}
