package com.Restoran.frontend.Dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;

import com.Restoran.backend.Controller.ReservasiController;
import com.Restoran.backend.Model.Meja;
import com.Restoran.backend.Model.Pelanggan;
import com.Restoran.backend.Model.Reservasi;

public class FormReservasi extends JDialog {

    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm");

    private final ReservasiController controller;
    private final Reservasi reservasiEdit;

    private final JComboBox<PelangganItem> cmbPelanggan = new JComboBox<>();
    private final JSpinner spTanggal = new JSpinner(new SpinnerDateModel(
            new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JTextField txtJamMulai = new JTextField("19:00", 12);
    private final JSpinner spDurasi = new JSpinner(new SpinnerNumberModel(120, 30, 660, 30));
    private final JSpinner spJumlahOrang = new JSpinner(new SpinnerNumberModel(2, 1, 100, 1));
    private final JComboBox<MejaItem> cmbMeja = new JComboBox<>();
    private final JComboBox<String> cmbStatus = new JComboBox<>();
    private final JTextArea txtCatatan = new JTextArea(3, 22);

    private boolean tersimpan;

    public FormReservasi(Window owner, ReservasiController controller, Reservasi reservasiEdit) {
        super(owner, reservasiEdit == null ? "Tambah Reservasi" : "Edit Reservasi",
                ModalityType.APPLICATION_MODAL);
        if (controller == null) {
            throw new IllegalArgumentException("Controller tidak boleh null.");
        }
        this.controller = controller;
        this.reservasiEdit = reservasiEdit;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        spTanggal.setEditor(new JSpinner.DateEditor(spTanggal, "yyyy-MM-dd"));
        cmbStatus.addItem("Baru");
        cmbStatus.addItem("Dikonfirmasi");
        cmbStatus.addItem("Selesai");

        initKomponen();
        muatPelanggan();
        isiDataAwal();
        pack();
        setMinimumSize(getSize());
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public boolean isTersimpan() {
        return tersimpan;
    }

    private void initKomponen() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 5, 6, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        tambahBaris(form, c, 0, "Pelanggan *", cmbPelanggan);
        tambahBaris(form, c, 1, "Tanggal *", spTanggal);
        tambahBaris(form, c, 2, "Jam Mulai (HH:mm) *", txtJamMulai);
        tambahBaris(form, c, 3, "Durasi (menit) *", spDurasi);
        tambahBaris(form, c, 4, "Jumlah Orang *", spJumlahOrang);

        JPanel pilihanMeja = new JPanel(new BorderLayout(6, 0));
        pilihanMeja.setPreferredSize(new Dimension(460, 36));
        cmbMeja.setPreferredSize(new Dimension(300, 32));
        pilihanMeja.add(cmbMeja, BorderLayout.CENTER);
        JButton btnCekMeja = new JButton("Cek Meja Tersedia");
        btnCekMeja.addActionListener(e -> cekMejaTersedia(true));
        pilihanMeja.add(btnCekMeja, BorderLayout.EAST);
        tambahBaris(form, c, 5, "Meja *", pilihanMeja);

        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        JScrollPane scrollCatatan = new JScrollPane(txtCatatan);
        scrollCatatan.setPreferredSize(new Dimension(460, 110));

        if (reservasiEdit != null) {
            tambahBaris(form, c, 6, "Status", cmbStatus);
            tambahBaris(form, c, 7, "Catatan", scrollCatatan);
        } else {
            tambahBaris(form, c, 6, "Catatan", scrollCatatan);
        }

        JButton btnSimpan = new JButton("Simpan Reservasi");
        JButton btnBatal = new JButton("Batal");
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnSimpan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        tombol.add(btnBatal);
        tombol.add(btnSimpan);

        add(form, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
    }

    private void tambahBaris(JPanel form, GridBagConstraints c, int baris, String teksLabel, Component input) {
        c.gridy = baris;
        c.gridx = 0;
        c.weightx = 0;
        form.add(new JLabel(teksLabel), c);
        c.gridx = 1;
        c.weightx = 1;
        form.add(input, c);
    }

    private void muatPelanggan() {
        try {
            cmbPelanggan.removeAllItems();
            for (Pelanggan pelanggan : controller.ambilDaftarPelanggan()) {
                cmbPelanggan.addItem(new PelangganItem(pelanggan));
            }
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private void isiDataAwal() {
        if (reservasiEdit == null) {
            return;
        }

        pilihPelanggan(reservasiEdit.getPelangganId());
        if (reservasiEdit.getTanggal() != null) {
            Date tanggal = Date.from(reservasiEdit.getTanggal()
                    .atStartOfDay(ZoneId.systemDefault()).toInstant());
            spTanggal.setValue(tanggal);
        }
        if (reservasiEdit.getJamMulai() != null) {
            txtJamMulai.setText(reservasiEdit.getJamMulai().format(FORMAT_JAM));
        }
        spDurasi.setValue(reservasiEdit.getDurasiMenit());
        spJumlahOrang.setValue(reservasiEdit.getJumlahOrang());
        cmbStatus.setSelectedItem(reservasiEdit.getStatus());
        txtCatatan.setText(reservasiEdit.getCatatan());

        cekMejaTersedia(false);
    }

    private void pilihPelanggan(int pelangganId) {
        for (int i = 0; i < cmbPelanggan.getItemCount(); i++) {
            PelangganItem item = cmbPelanggan.getItemAt(i);
            if (item.pelanggan.getId() == pelangganId) {
                cmbPelanggan.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cekMejaTersedia(boolean tampilkanPesan) {
        try {
            LocalDate tanggal = bacaTanggal();
            LocalTime jamMulai = bacaJam();
            int durasi = (Integer) spDurasi.getValue();
            int jumlahOrang = (Integer) spJumlahOrang.getValue();
            int idYangDiabaikan = reservasiEdit == null ? 0 : reservasiEdit.getId();

            int mejaSebelumnya = -1;
            MejaItem pilihanLama = (MejaItem) cmbMeja.getSelectedItem();
            if (pilihanLama != null) {
                mejaSebelumnya = pilihanLama.meja.getId();
            } else if (reservasiEdit != null) {
                mejaSebelumnya = reservasiEdit.getMejaId();
            }

            cmbMeja.removeAllItems();
            for (Meja meja : controller.cariMejaTersedia(
                    tanggal, jamMulai, durasi, jumlahOrang, idYangDiabaikan)) {
                cmbMeja.addItem(new MejaItem(meja));
            }

            pilihMeja(mejaSebelumnya);
            if (cmbMeja.getItemCount() == 0 && tampilkanPesan) {
                JOptionPane.showMessageDialog(this,
                        "Tidak ada meja yang tersedia untuk tanggal, jam, durasi, dan jumlah orang tersebut.",
                        "Meja Tidak Tersedia", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (ParseException ex) {
            peringatan("Format tanggal tidak valid. Gunakan yyyy-MM-dd.", spTanggal);
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private void pilihMeja(int mejaId) {
        for (int i = 0; i < cmbMeja.getItemCount(); i++) {
            if (cmbMeja.getItemAt(i).meja.getId() == mejaId) {
                cmbMeja.setSelectedIndex(i);
                return;
            }
        }
        if (cmbMeja.getItemCount() > 0) {
            cmbMeja.setSelectedIndex(0);
        }
    }

    private void simpan() {
        try {
            PelangganItem pelangganItem = (PelangganItem) cmbPelanggan.getSelectedItem();
            MejaItem mejaItem = (MejaItem) cmbMeja.getSelectedItem();
            if (pelangganItem == null) {
                peringatan("Pilih pelanggan terlebih dahulu.", cmbPelanggan);
                return;
            }
            if (mejaItem == null) {
                peringatan("Klik Cek Meja Tersedia, lalu pilih meja yang tersedia.", cmbMeja);
                return;
            }

            Reservasi reservasi = new Reservasi(
                    pelangganItem.pelanggan.getId(),
                    mejaItem.meja.getId(),
                    bacaTanggal(),
                    bacaJam(),
                    (Integer) spDurasi.getValue(),
                    (Integer) spJumlahOrang.getValue(),
                    txtCatatan.getText().trim());

            if (reservasiEdit == null) {
                controller.tambah(reservasi);
            } else {
                reservasi.setId(reservasiEdit.getId());
                reservasi.setKodeBooking(reservasiEdit.getKodeBooking());
                reservasi.setStatus((String) cmbStatus.getSelectedItem());
                controller.ubah(reservasi);
            }

            JOptionPane.showMessageDialog(this, "Data reservasi berhasil disimpan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            tersimpan = true;
            dispose();
        } catch (DateTimeParseException ex) {
            peringatan("Format jam harus HH:mm, contoh 19:30.", txtJamMulai);
        } catch (ParseException ex) {
            peringatan("Format tanggal tidak valid. Gunakan yyyy-MM-dd.", spTanggal);
        } catch (RuntimeException ex) {
            tampilkanError(ex);
        }
    }

    private LocalDate bacaTanggal() throws ParseException {
        spTanggal.commitEdit();
        Date tanggal = (Date) spTanggal.getValue();
        return tanggal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private LocalTime bacaJam() {
        return LocalTime.parse(txtJamMulai.getText().trim(), FORMAT_JAM);
    }

    private void peringatan(String pesan, Component fokus) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
        fokus.requestFocusInWindow();
    }

    private void tampilkanError(RuntimeException ex) {
        boolean peringatan = ex instanceof IllegalArgumentException;
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                peringatan ? "Data Tidak Valid" : "Kesalahan",
                peringatan ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private static class PelangganItem {
        private final Pelanggan pelanggan;

        private PelangganItem(Pelanggan pelanggan) {
            this.pelanggan = pelanggan;
        }

        @Override
        public String toString() {
            return pelanggan.getNama() + " - " + pelanggan.getTelepon();
        }
    }

    private static class MejaItem {
        private final Meja meja;

        private MejaItem(Meja meja) {
            this.meja = meja;
        }

        @Override
        public String toString() {
            return meja.getNomor() + " - " + meja.getTipe()
                    + " (kapasitas " + meja.getKapasitas() + " orang)";
        }
    }
}
