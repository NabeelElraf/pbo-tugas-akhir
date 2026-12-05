package com.Restoran.frontend.Dialog;

import com.Restoran.backend.Model.Pelanggan;
import javax.swing.*;
import java.awt.*;

public class FormPelanggan extends JDialog {
    private final JTextField namaField = new JTextField(24);
    private final JTextField teleponField = new JTextField(24);
    private final JTextField emailField = new JTextField(24);
    private boolean submitted;

    public FormPelanggan(Window owner, Pelanggan pelanggan) {
        super(owner, pelanggan == null ? "Tambah Pelanggan" : "Edit Pelanggan", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; fields.add(new JLabel("Nama *"), c);
        c.gridx = 1; fields.add(namaField, c);
        c.gridx = 0; c.gridy++; fields.add(new JLabel("Telepon *"), c);
        c.gridx = 1; fields.add(teleponField, c);
        c.gridx = 0; c.gridy++; fields.add(new JLabel("Email"), c);
        c.gridx = 1; fields.add(emailField, c);
        if (pelanggan != null) {
            namaField.setText(pelanggan.getNama());
            teleponField.setText(pelanggan.getTelepon());
            emailField.setText(pelanggan.getEmail());
        }
        JButton simpan = new JButton("Simpan");
        JButton batal = new JButton("Batal");
        simpan.addActionListener(e -> { submitted = true; dispose(); });
        batal.addActionListener(e -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(batal); actions.add(simpan);
        add(fields, BorderLayout.CENTER); add(actions, BorderLayout.SOUTH);
        pack(); setLocationRelativeTo(owner);
    }

    public boolean isSubmitted() { return submitted; }
    public String getNama() { return namaField.getText().trim(); }
    public String getTelepon() { return teleponField.getText().trim(); }
    public String getEmail() { return emailField.getText().trim(); }
}
