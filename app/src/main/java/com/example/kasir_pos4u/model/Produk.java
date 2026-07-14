package com.example.kasir_pos4u.model;

public class Produk {

    private final String namaProduk;
    private final int hargaProduk;

    public Produk(String namaProduk, int hargaProduk) {
        this.namaProduk = namaProduk;
        this.hargaProduk = hargaProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public int getHargaProduk() {
        return hargaProduk;
    }

    @Override
    public String toString() {
        return namaProduk;
    }
}