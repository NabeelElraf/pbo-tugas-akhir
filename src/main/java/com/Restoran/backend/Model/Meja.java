package com.Restoran.backend.Model;

import java.util.List;

public class Meja {
    public static final List<String> DAFTAR_TIPE = List.of("Reguler", "VIP", "Outdoor");

    private int id;
    private String nomor;
    private int kapasitas;
    private String tipe;
    private double biayaDasar;

    public Meja(String nomor, int kapasitas, String tipe, double biayaDasar) {
        this.nomor = nomor;
        this.kapasitas = kapasitas;
        this.tipe = tipe;
        this.biayaDasar = biayaDasar;
    }

    public Meja(int id, String nomor, int kapasitas, String tipe, double biayaDasar) {
        this(nomor, kapasitas, tipe, biayaDasar);
        this.id = id;
    }

    public int getId() { return id; }
    public String getNomor() { return nomor; }
    public void setNomor(String nomor) { this.nomor = nomor; }
    public int getKapasitas() { return kapasitas; }
    public String getTipe() { return tipe; }
    public double getBiayaDasar() { return biayaDasar; }
}
