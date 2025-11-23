package com.example.mindblown.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.mindblown.R;
import com.example.mindblown.adapters.ChatAdapter;
import com.example.mindblown.models.ChatMessage;
import com.example.mindblown.dto.ChatRequest;
import com.example.mindblown.dto.ChatResponse;
import com.example.mindblown.network.ApiClient;

public class ChatFragment extends Fragment {

    private RecyclerView rvChat;
    private EditText etMessage;
    private Button btnSend;

    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvChat = view.findViewById(R.id.rvChat);
        etMessage = view.findViewById(R.id.etMessage);
        btnSend = view.findViewById(R.id.btnSend);

        // Setup RecyclerView
        messageList = new ArrayList<>();
        // Tambahkan pesan pembuka dari AI
        messageList.add(new ChatMessage("Halo! Ceritakan harimu, aku siap mendengarkan...", false));

        chatAdapter = new ChatAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true); // Agar chat mulai dari bawah jika penuh (opsional)
        rvChat.setLayoutManager(layoutManager);
        rvChat.setAdapter(chatAdapter);

        btnSend.setOnClickListener(v -> {
            String message = etMessage.getText().toString().trim();
            if (message.isEmpty()) {
                Toast.makeText(getContext(), "Ketik sesuatu dulu...", Toast.LENGTH_SHORT).show();
                return;
            }
            sendMessageToAi(message);
        });
    }

    private void sendMessageToAi(String message) {
        // 1. Tampilkan pesan User di layar (kanan)
        messageList.add(new ChatMessage(message, true));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);

        // Kosongkan input & disable tombol
        etMessage.setText("");
        btnSend.setEnabled(false);

        // 2. Tambahkan indikator loading "Sedang mengetik..." (opsional, kita pakai teks AI sementara)
        // Untuk simplisitas, kita tunggu respons baru add bubble AI

        SharedPreferences preferences = getActivity().getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        String token = preferences.getString("TOKEN", "");
        ChatRequest request = new ChatRequest(message);

        ApiClient.getApiService().chatWithAi(token, request).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                btnSend.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    String reply = response.body().getReply();

                    // 3. Tampilkan Balasan AI (kiri)
                    messageList.add(new ChatMessage(reply, false));
                    chatAdapter.notifyItemInserted(messageList.size() - 1);
                    rvChat.smoothScrollToPosition(messageList.size() - 1);
                } else {
                    Toast.makeText(getContext(), "Gagal terhubung ke AI", Toast.LENGTH_SHORT).show();
                    // Hapus pesan user jika gagal? Atau biarkan saja dengan tanda seru (fitur lanjutan)
                }
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                btnSend.setEnabled(true);
                Toast.makeText(getContext(), "Error Koneksi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}