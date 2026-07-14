package com.example.kasir_pos4u.service;

public class TransaksiService {

    public boolean uangCukup(int uangBayar, int totalBelanja) {
        return uangBayar >= totalBelanja;
    }

    public int hitungKembalian(int uangBayar, int totalBelanja) {
        return uangBayar - totalBelanja;
    }
}