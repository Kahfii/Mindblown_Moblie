package com.example.mindblown.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.mindblown.R;
import com.example.mindblown.activities.LoginActivity;
import com.example.mindblown.dto.UserResponse;
import com.example.mindblown.dto.UpdateProfileRequest;
import com.example.mindblown.dto.MessageResponse;
import com.example.mindblown.network.ApiClient;

public class ProfileFragment extends Fragment {

    private Button btnLogout;
    private TextView tvProfileName, tvProfileEmail, btnEditProfile;
    private ImageView ivProfilePhoto;

    // Variabel untuk Edit Foto
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private Bitmap selectedBitmap; // Bitmap BARU yang dipilih dari galeri
    private Bitmap currentProfileBitmap; // Bitmap LAMA yang sedang dipakai (dari server)
    private ImageView ivDialogPhotoPreview;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // 1. Inisialisasi View
        btnLogout = view.findViewById(R.id.btnLogout);
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        ivProfilePhoto = view.findViewById(R.id.ivProfilePhoto);
        btnEditProfile = view.findViewById(R.id.tvEditProfileMenu);

        setupImagePicker();
        fetchUserData();

        btnLogout.setOnClickListener(v -> logout());

        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> showEditDialog());
        }

        return view;
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            selectedBitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), imageUri);

                            if (ivDialogPhotoPreview != null) {
                                ivDialogPhotoPreview.setImageBitmap(selectedBitmap);
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
        );
    }

    private void fetchUserData() {
        String token = getToken();
        ApiClient.getApiService().getMyProfile(token).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse user = response.body();
                    tvProfileName.setText(user.getUsername());
                    tvProfileEmail.setText(user.getEmail());

                    // Decode Base64 Photo ke Bitmap
                    if (user.getPhoto() != null && !user.getPhoto().isEmpty()) {
                        try {
                            byte[] decodedString = Base64.decode(user.getPhoto(), Base64.DEFAULT);
                            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);

                            // SIMPAN KE VARIABEL GLOBAL
                            currentProfileBitmap = decodedByte;

                            // Tampilkan di Profil Utama
                            ivProfilePhoto.setImageBitmap(decodedByte);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
            }
        });
    }

    private void showEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_profile, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        EditText etEditUsername = dialogView.findViewById(R.id.etEditUsername);
        Button btnSave = dialogView.findViewById(R.id.btnSaveProfile);
        ivDialogPhotoPreview = dialogView.findViewById(R.id.ivEditPhoto);

        // Isi username saat ini
        etEditUsername.setText(tvProfileName.getText().toString());

        // === LOGIKA TAMBAHAN: TAMPILKAN FOTO SAAT INI DI DIALOG ===
        if (currentProfileBitmap != null) {
            // Jika user punya foto profil, pasang di dialog
            ivDialogPhotoPreview.setImageBitmap(currentProfileBitmap);
        } else {
            // Jika tidak punya, pasang default
            ivDialogPhotoPreview.setImageResource(R.drawable.ic_profile);
        }
        // ==========================================================

        ivDialogPhotoPreview.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> {
            String newUsername = etEditUsername.getText().toString().trim();
            // Gunakan selectedBitmap jika user memilih foto baru,
            // jika tidak (null), backend sebaiknya tidak mengubah foto (atau kirim foto lama).
            // Di sini kita kirim selectedBitmap. Jika null, logika updateProfile akan menanganinya.
            updateProfile(newUsername, selectedBitmap, dialog);
        });

        dialog.show();
    }

    private void updateProfile(String username, Bitmap bitmap, AlertDialog dialog) {
        String photoBase64 = null;

        if (bitmap != null) {
            // Resize dan Kompresi (Penting!)
            Bitmap resizedBitmap = getResizedBitmap(bitmap, 800);

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 60, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            photoBase64 = Base64.encodeToString(byteArray, Base64.DEFAULT);
        } else {
            // Jika user tidak memilih foto baru, kita bisa mengirim null.
            // Backend harus dimodifikasi sedikit agar: "Jika photo == null, jangan update field photo di DB"
            // Atau kirim ulang base64 lama (kurang efisien tapi mudah)
            // Untuk sekarang, kita kirim null, backend Anda sudah handle "if (photo) user.photo = photo"
        }

        UpdateProfileRequest request = new UpdateProfileRequest(username, photoBase64);
        String token = getToken();

        ApiClient.getApiService().updateProfile(token, request).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Profil Diperbarui!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    selectedBitmap = null; // Reset bitmap pilihan baru
                    // currentProfileBitmap akan diupdate otomatis oleh fetchUserData()
                    fetchUserData();
                } else {
                    Toast.makeText(getContext(), "Gagal update profil: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Error koneksi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public Bitmap getResizedBitmap(Bitmap image, int maxSize) {
        int width = image.getWidth();
        int height = image.getHeight();

        float bitmapRatio = (float) width / (float) height;
        if (bitmapRatio > 1) {
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(image, width, height, true);
    }

    private String getToken() {
        SharedPreferences preferences = getActivity().getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        return preferences.getString("TOKEN", "");
    }

    private void logout() {
        SharedPreferences preferences = getActivity().getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}