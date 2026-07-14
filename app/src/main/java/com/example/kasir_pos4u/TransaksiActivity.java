package com.example.kasir_pos4u;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.kasir_pos4u.model.ItemKeranjang;
import com.example.kasir_pos4u.model.Produk;
import com.example.kasir_pos4u.service.KeranjangService;
import com.example.kasir_pos4u.service.ProdukService;
import com.example.kasir_pos4u.service.TransaksiService;
import com.example.kasir_pos4u.util.RupiahFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class TransaksiActivity extends AppCompatActivity {

    private Spinner spinnerProduk;
    private TextInputEditText etHarga, etJumlah, etUangBayar;
    private MaterialButton btnTambahKeranjang, btnKosongkanKeranjang, btnProses;
    private TextView tvTotalBelanja, tvKembalian;
    private LinearLayout layoutKeranjang;

    private ProdukService  produkService;
    private KeranjangService keranjangService;
    private TransaksiService transaksiService;

    private List<Produk> produkList;
    private int totalBelanjaCalculated = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaksi);

        initService();
        initView();
        setupSpinner();
        setupButton();
        updateTampilanKeranjang();
        resetKembalian();
    }

    private void initService() {
        produkService = new ProdukService();
        keranjangService = new KeranjangService();
        transaksiService = new TransaksiService();

        produkList = produkService.getDaftarProduk();
    }

    private void initView() {
        spinnerProduk = findViewById(R.id.spinnerProduk);
        etHarga = findViewById(R.id.etHarga);
        etJumlah = findViewById(R.id.etJumlah);
        etUangBayar = findViewById(R.id.etUangBayar);

        btnTambahKeranjang = findViewById(R.id.btnTambahKeranjang);
        btnKosongkanKeranjang = findViewById(R.id.btnKosongkanKeranjang);
        btnProses = findViewById(R.id.btnProses);

        tvTotalBelanja = findViewById(R.id.tvTotalBelanja);
        tvKembalian = findViewById(R.id.tvKembalian);
        layoutKeranjang = findViewById(R.id.layoutKeranjang);
    }

    private void setupSpinner() {
        ArrayAdapter<Produk> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                produkList
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProduk.setAdapter(adapter);

        spinnerProduk.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tampilkanHargaProduk(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                etHarga.setText("");
            }
        });
    }

    private void setupButton() {
        btnTambahKeranjang.setOnClickListener(v -> tambahProdukKeKeranjang());
        btnKosongkanKeranjang.setOnClickListener(v -> kosongkanKeranjang());
        btnProses.setOnClickListener(v -> prosesTransaksi());
    }

    private void tampilkanHargaProduk(int position) {
        Produk produk = produkList.get(position);

        if (position == 0) {
            etHarga.setText("");
        } else {
            etHarga.setText(RupiahFormatter.format(produk.getHargaProduk()));
        }
    }

    private void tambahProdukKeKeranjang() {
        int selectedIndex = spinnerProduk.getSelectedItemPosition();
        String qtyStr = getInputText(etJumlah);

        if (selectedIndex == 0) {
            showToast(R.string.pilih_produk_dulu, Toast.LENGTH_SHORT);
            return;
        }

        if (qtyStr.isEmpty()) {
            showToast(R.string.masukkan_jumlah_item, Toast.LENGTH_SHORT);
            return;
        }

        int qty;

        try {
            qty = Integer.parseInt(qtyStr);
        } catch (NumberFormatException e) {
            showToast(R.string.jumlah_harus_angka, Toast.LENGTH_SHORT);
            return;
        }

        if (qty <= 0) {
            showToast(R.string.jumlah_lebih_dari_nol, Toast.LENGTH_SHORT);
            return;
        }

        Produk produkDipilih = produkList.get(selectedIndex);

        keranjangService.tambahProduk(produkDipilih, qty);

        updateTampilanKeranjang();
        resetInputProduk();
        resetKembalian();

        showToast(R.string.berhasil_tambah_keranjang, Toast.LENGTH_SHORT);
    }

    private void updateTampilanKeranjang() {
        layoutKeranjang.removeAllViews();

        if (keranjangService.isKosong()) {
            tampilkanKeranjangKosong();
            totalBelanjaCalculated = 0;
            tvTotalBelanja.setText(RupiahFormatter.format(0));
            return;
        }

        for (ItemKeranjang item : keranjangService.getKeranjangList()) {
            TextView tvItem = new TextView(this);

            tvItem.setText(getString(
                    R.string.format_item_keranjang,
                    item.getProduk().getNamaProduk(),
                    item.getQty(),
                    RupiahFormatter.format(item.getProduk().getHargaProduk()),
                    RupiahFormatter.format(item.getSubtotal())
            ));

            tvItem.setTextColor(ContextCompat.getColor(this, R.color.navy_primary));
            tvItem.setTextSize(14);
            tvItem.setPadding(0, 8, 0, 8);

            layoutKeranjang.addView(tvItem);
        }

        totalBelanjaCalculated = keranjangService.hitungTotalBelanja();
        tvTotalBelanja.setText(RupiahFormatter.format(totalBelanjaCalculated));
    }

    private void tampilkanKeranjangKosong() {
        TextView tvKosong = new TextView(this);

        tvKosong.setText(R.string.keranjang_masih_kosong);
        tvKosong.setTextColor(ContextCompat.getColor(this, R.color.text_gray));
        tvKosong.setTextSize(14);
        tvKosong.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);

        layoutKeranjang.addView(tvKosong);
    }

    private void kosongkanKeranjang() {
        if (keranjangService.isKosong()) {
            showToast(R.string.keranjang_masih_kosong, Toast.LENGTH_SHORT);
            return;
        }

        keranjangService.kosongkanKeranjang();

        updateTampilanKeranjang();
        resetKembalian();

        showToast(R.string.keranjang_berhasil_dikosongkan, Toast.LENGTH_SHORT);
    }

    private void prosesTransaksi() {
        String uangStr = getInputText(etUangBayar);

        if (keranjangService.isKosong()) {
            showToast(R.string.keranjang_masih_kosong, Toast.LENGTH_SHORT);
            return;
        }

        if (uangStr.isEmpty()) {
            showToast(R.string.masukkan_uang_bayar, Toast.LENGTH_SHORT);
            return;
        }

        int uangBayar;

        try {
            uangBayar = Integer.parseInt(uangStr);
        } catch (NumberFormatException e) {
            showToast(R.string.uang_bayar_harus_angka, Toast.LENGTH_SHORT);
            return;
        }

        if (!transaksiService.uangCukup(uangBayar, totalBelanjaCalculated)) {
            showToast(R.string.transaksi_gagal_uang_kurang, Toast.LENGTH_LONG);

            tvKembalian.setText(RupiahFormatter.format(0));
            tvKembalian.setTextColor(ContextCompat.getColor(this, R.color.red_total));
            return;
        }

        int kembalian = transaksiService.hitungKembalian(uangBayar, totalBelanjaCalculated);

        tvKembalian.setText(RupiahFormatter.format(kembalian));
        tvKembalian.setTextColor(ContextCompat.getColor(this, R.color.green_success));

        showToast(R.string.transaksi_berhasil, Toast.LENGTH_SHORT);
    }

    private void resetInputProduk() {
        spinnerProduk.setSelection(0);
        etHarga.setText("");
        etJumlah.setText("");
    }

    private void resetKembalian() {
        tvKembalian.setText(RupiahFormatter.format(0));
        tvKembalian.setTextColor(ContextCompat.getColor(this, R.color.green_success));
    }

    private String getInputText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }

    private void showToast(int messageResId, int duration) {
        Toast.makeText(this, getString(messageResId), duration).show();
    }
}