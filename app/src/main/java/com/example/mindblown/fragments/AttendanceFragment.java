package com.example.mindblown.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.mindblown.R;
import com.example.mindblown.adapters.AttendanceAdapter;
import com.example.mindblown.models.AttendanceLog;
import com.example.mindblown.dto.EmotionRequest;
import com.example.mindblown.dto.EmotionResponse;
import com.example.mindblown.network.ApiClient;

public class AttendanceFragment extends Fragment {

    private EditText etEmotionInput;
    private Button btnSubmitAttendance;
    private TextView tvEmotionResult;
    private RecyclerView rvHistory;
    private AttendanceAdapter adapter;
    private List<AttendanceLog> historyList;

    // Flag untuk mengecek status absensi hari ini
    private boolean isSubmittedToday = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_attendance, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etEmotionInput = view.findViewById(R.id.etEmotionInput);
        btnSubmitAttendance = view.findViewById(R.id.btnSubmitAttendance);
        tvEmotionResult = view.findViewById(R.id.tvEmotionResult);
        rvHistory = view.findViewById(R.id.rvHistory);

        // Setup RecyclerView
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        historyList = new ArrayList<>();
        adapter = new AttendanceAdapter(historyList);
        rvHistory.setAdapter(adapter);

        // Load History saat pertama dibuka
        fetchHistory();

        btnSubmitAttendance.setOnClickListener(v -> {
            // 1. Cek apakah sudah absen hari ini
            if (isSubmittedToday) {
                Toast.makeText(getContext(), "Anda sudah absensi hari ini", Toast.LENGTH_SHORT).show();
                return; // Stop, jangan lanjut ke proses submit
            }

            String text = etEmotionInput.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(getContext(), "Isi perasaanmu dulu ya...", Toast.LENGTH_SHORT).show();
                return;
            }
            analyzeEmotion(text);
        });
    }

    private String getToken() {
        SharedPreferences preferences = getActivity().getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        return preferences.getString("TOKEN", "");
    }

    private void fetchHistory() {
        ApiClient.getApiService().getAttendanceHistory(getToken()).enqueue(new Callback<List<AttendanceLog>>() {
            @Override
            public void onResponse(Call<List<AttendanceLog>> call, Response<List<AttendanceLog>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    historyList.clear();
                    historyList.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    // 2. Cek riwayat untuk menentukan status tombol
                    checkIfSubmittedToday(historyList);
                }
            }

            @Override
            public void onFailure(Call<List<AttendanceLog>> call, Throwable t) {
                // Silent fail untuk history agar tidak mengganggu UX
            }
        });
    }

    // Logika baru untuk mengecek tanggal
    private void checkIfSubmittedToday(List<AttendanceLog> logs) {
        // Ambil tanggal hari ini (Format: yyyy-MM-dd)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayStr = sdf.format(new Date());

        isSubmittedToday = false; // Reset dulu

        for (AttendanceLog log : logs) {
            // log.getCreatedAt() formatnya ISO (misal: 2023-10-27T10:00:00...)
            String logDate = log.getCreatedAt();

            // Cek apakah tanggal log dimulai dengan tanggal hari ini
            if (logDate != null && logDate.startsWith(todayStr)) {
                isSubmittedToday = true;
                break;
            }
        }

        updateButtonState();
    }

    // Mengubah tampilan tombol berdasarkan status
    private void updateButtonState() {
        if (isSubmittedToday) {
            btnSubmitAttendance.setText("Sudah Absensi Hari Ini");
            btnSubmitAttendance.setBackgroundColor(Color.GRAY); // Ubah warna jadi abu-abu
            etEmotionInput.setEnabled(false); // Matikan input teks juga biar rapi
            etEmotionInput.setHint("Kembali lagi besok ya!");
        } else {
            btnSubmitAttendance.setText("Submit Absensi");
            // Kembalikan warna ke default (biasanya null atau colorPrimary)
            // btnSubmitAttendance.setBackgroundColor(getResources().getColor(R.color.purple_500));
            // Atau biarkan default style handle warna aktifnya
            etEmotionInput.setEnabled(true);
            etEmotionInput.setHint("Contoh: Saya merasa sedikit lelah tapi bersemangat...");
        }
    }

    private void analyzeEmotion(String text) {
        btnSubmitAttendance.setEnabled(false); // Disable fisik sementara saat loading
        btnSubmitAttendance.setText("Menganalisis...");
        tvEmotionResult.setText("Sedang mendeteksi emosi...");

        EmotionRequest request = new EmotionRequest(text);

        ApiClient.getApiService().analyzeEmotion(getToken(), request).enqueue(new Callback<EmotionResponse>() {
            @Override
            public void onResponse(Call<EmotionResponse> call, Response<EmotionResponse> response) {
                btnSubmitAttendance.setEnabled(true); // Enable fisik kembali

                if (response.isSuccessful() && response.body() != null) {
                    String emotion = response.body().getDetectedEmotion();
                    tvEmotionResult.setText("Hasil: " + emotion);
                    Toast.makeText(getContext(), "Absensi Berhasil!", Toast.LENGTH_SHORT).show();
                    etEmotionInput.setText("");

                    // Set flag manual agar langsung berubah tanpa menunggu fetchHistory selesai
                    isSubmittedToday = true;
                    updateButtonState();

                    // Refresh list history
                    fetchHistory();

                } else {
                    // Tangani Error (Misal: Sudah absen hari ini tapi lolos pengecekan lokal)
                    try {
                        String errorBody = response.errorBody().string();
                        JSONObject jsonObject = new JSONObject(errorBody);
                        String msg = jsonObject.getString("msg");
                        tvEmotionResult.setText(msg);

                        if (msg.toLowerCase().contains("sudah melakukan absensi")) {
                            isSubmittedToday = true;
                            updateButtonState();
                        }

                        Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        tvEmotionResult.setText("Gagal absen.");
                    }
                    btnSubmitAttendance.setText("Submit Absensi"); // Reset text jika gagal
                }
            }

            @Override
            public void onFailure(Call<EmotionResponse> call, Throwable t) {
                btnSubmitAttendance.setEnabled(true);
                btnSubmitAttendance.setText("Submit Absensi");
                tvEmotionResult.setText("Error koneksi.");
            }
        });
    }
}