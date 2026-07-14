package com.example.kasir_pos4u;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kasir_pos4u.service.AuthService;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;

    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authService = new AuthService();

        initView();
        setupButton();
    }

    private void initView() {
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
    }

    private void setupButton() {
        btnLogin.setOnClickListener(v -> prosesLogin());
    }

    private void prosesLogin() {
        String username = getInputText(etUsername);
        String password = getInputText(etPassword);

        if (username.isEmpty()) {
            showToast(R.string.username_tidak_boleh_kosong);
            return;
        }

        if (password.isEmpty()) {
            showToast(R.string.password_tidak_boleh_kosong);
            return;
        }

        if (authService.login(username, password)) {
            showToast(R.string.login_berhasil);
            pindahKeTransaksi();
        } else {
            showToast(R.string.login_gagal);
        }
    }

    private void pindahKeTransaksi() {
        Intent intent = new Intent(LoginActivity.this, TransaksiActivity.class);
        startActivity(intent);
        finish();
    }

    private String getInputText(EditText editText) {
        return editText.getText().toString().trim();
    }

    private void showToast(int messageResId) {
        Toast.makeText(this, getString(messageResId), Toast.LENGTH_SHORT).show();
    }
}