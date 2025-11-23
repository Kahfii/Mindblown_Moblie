package com.example.mindblown.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mindblown.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Menyembunyikan ActionBar agar splash screen full screen dan bersih
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Handler untuk menunda eksekusi selama 5 detik
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                checkLoginStatus();
            }
        }, 5000); // 5000 ms = 5 detik
    }

    private void checkLoginStatus() {
        // Cek apakah ada token tersimpan di SharedPreferences
        SharedPreferences preferences = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
        String token = preferences.getString("TOKEN", null);

        Intent intent;
        if (token != null) {
            // Jika token ada, berarti user sudah login -> Ke Main
            intent = new Intent(SplashActivity.this, MainActivity.class);
        } else {
            // Jika token tidak ada -> Ke Login
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        }

        startActivity(intent);
        finish(); // PENTING: Agar user tidak bisa kembali ke Splash Screen dengan tombol Back
    }
}