package com.example.mindblown.activities;

import android.content.Intent;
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
import com.example.mindblown.dto.RegisterRequest;
import com.example.mindblown.dto.MessageResponse;
import com.example.mindblown.network.ApiClient;
import com.example.mindblown.network.ApiService;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextUsername;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private Button buttonRegister;
    private TextView tvGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register); // Pastikan nama layout Anda sesuai

        editTextUsername = findViewById(R.id.etRegisterUsername);
        editTextEmail = findViewById(R.id.etRegisterEmail); // Sesuaikan ID
        editTextPassword = findViewById(R.id.etRegisterPassword); // Sesuaikan ID
        buttonRegister = findViewById(R.id.btnRegister); // Sesuaikan ID
        tvGoToLogin = findViewById(R.id.tvGoToLogin);
        
        // Navigasi ke LoginActivity
        tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        buttonRegister.setOnClickListener(v -> {
            // 1. Ambil data dari EditText
            String username = editTextUsername.getText().toString().trim();
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            // Validasi sederhana
            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validasi username minimal 3 karakter
            if (username.length() < 3) {
                Toast.makeText(RegisterActivity.this, "Username minimal 3 karakter", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validasi email format
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(RegisterActivity.this, "Format email tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validasi password minimal 6 karakter
            if (password.length() < 6) {
                Toast.makeText(RegisterActivity.this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. Buat objek Request
            RegisterRequest registerRequest = new RegisterRequest(username, email, password);

            // 3. Panggil API
            ApiService apiService = ApiClient.getApiService();
            Call<MessageResponse> call = apiService.registerUser(registerRequest);

            // 4. Jalankan panggilan secara asynchronous (di background)
            call.enqueue(new Callback<MessageResponse>() {
                @Override
                public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                    // Cek apakah server merespons (bahkan jika itu error 400 atau 500)
                    if (response.isSuccessful()) {
                        // Kode 201 (Created)
                        MessageResponse msgResponse = response.body();
                        if (msgResponse != null && msgResponse.getMsg() != null) {
                            Toast.makeText(RegisterActivity.this, "Sukses: " + msgResponse.getMsg(), Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(RegisterActivity.this, "Registrasi berhasil!", Toast.LENGTH_LONG).show();
                        }
                        
                        // Pindah ke LoginActivity setelah registrasi berhasil
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();

                    } else {
                        // Tangani error (misal: 400 - Email sudah ada)
                        if (response.code() == 400) {
                            Toast.makeText(RegisterActivity.this, "Email sudah terdaftar", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(RegisterActivity.this, "Registrasi gagal. Kode: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                        // Anda bisa parse response.errorBody() di sini jika mau
                    }
                }

                @Override
                public void onFailure(Call<MessageResponse> call, Throwable t) {
                    // Gagal terhubung ke server (misal: server mati, tidak ada internet)
                    Toast.makeText(RegisterActivity.this, "Gagal terhubung ke server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}