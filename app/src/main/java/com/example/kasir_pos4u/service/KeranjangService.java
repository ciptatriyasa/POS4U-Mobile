package com.example.kasir_pos4u.service;

import com.example.kasir_pos4u.model.ItemKeranjang;
import com.example.kasir_pos4u.model.Produk;

import java.util.ArrayList;
import java.util.List;

public class KeranjangService {

    private final List<ItemKeranjang> keranjangList = new ArrayList<>();

    public void tambahProduk(Produk produk, int qty) {
        for (ItemKeranjang item : keranjangList) {
            if (item.getProduk().getNamaProduk().equals(produk.getNamaProduk())) {
                item.tambahQty(qty);
                return;
            }
        }

        keranjangList.add(new ItemKeranjang(produk, qty));
    }

    public void kosongkanKeranjang() {
        keranjangList.clear();
    }

    public List<ItemKeranjang> getKeranjangList() {

        return keranjangList;
    }

    public boolean isKosong() {
        return keranjangList.isEmpty();
    }

    public int hitungTotalBelanja() {
        int total = 0;

        for (ItemKeranjang item : keranjangList) {
            total += item.getSubtotal();
        }

        return total;
    }
}