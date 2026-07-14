package com.example.kasir_pos4u.util;

import java.text.NumberFormat;
import java.util.Locale;

public class RupiahFormatter {

    private static final NumberFormat formatRupiah =
            NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public static String format(int nominal) {
        return formatRupiah.format(nominal);
    }
}