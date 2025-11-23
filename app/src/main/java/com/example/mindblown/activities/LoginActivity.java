package com.example.mindblown.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.mindblown.R;
import com.example.mindblown.dto.LoginRequest;
import com.example.mindblown.dto.LoginResponse;
import com.example.mindblown.network.ApiClient;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvGoToRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        btnLogin.setOnClickListener(v -> {
            String emailOrUsername = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if(emailOrUsername.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Isi email/username dan password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validasi input tidak boleh kosong saja, tidak perlu validasi email format
            // karena bisa berupa username atau email
            if (emailOrUsername.length() < 3) {
                Toast.makeText(this, "Email/username minimal 3 karakter", Toast.LENGTH_SHORT).show();
                return;
            }

            loginUser(emailOrUsername, password);
        });
    }

    private void loginUser(String emailOrUsername, String password) {
        LoginRequest request = new LoginRequest(emailOrUsername, password);

        ApiClient.getApiService().loginUser(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // 1. Ambil Token dari respons
                    String token = response.body().getToken();

                    // 2. Simpan Token ke SharedPreferences (Penyimpanan lokal HP)
                    SharedPreferences preferences = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
                    SharedPreferences.Editor editor = preferences.edit();
                    editor.putString("TOKEN", token);
                    editor.apply();

                    Toast.makeText(LoginActivity.this, "Login Berhasil!", Toast.LENGTH_SHORT).show();

                    // 3. Pindah ke MainActivity (Halaman Utama Aplikasi)
                    // Pastikan Anda sudah membuat MainActivity
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish(); // Agar user tidak bisa kembali ke login dengan tombol back

                } else {
                    // Handle different error codes
                    if (response.code() == 401) {
                        Toast.makeText(LoginActivity.this, "Email atau password salah", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 404) {
                        Toast.makeText(LoginActivity.this, "Akun tidak ditemukan", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(LoginActivity.this, "Login Gagal. Kode: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}