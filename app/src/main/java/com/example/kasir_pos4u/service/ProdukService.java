package com.example.kasir_pos4u.service;

import com.example.kasir_pos4u.model.Produk;

import java.util.ArrayList;
import java.util.List;

public class ProdukService {

    public List<Produk> getDaftarProduk() {
        List<Produk> produkList = new ArrayList<>();

        produkList.add(new Produk("Pilih Produk Dari Katalog", 0));
        produkList.add(new Produk("Es Kopi", 15000));
        produkList.add(new Produk("Teh Manis Hangat", 6000));
        produkList.add(new Produk("Roti Bakar Cokelat", 12000));
        produkList.add(new Produk("Indomie Goreng Spesial", 10000));

        return produkList;
    }
}