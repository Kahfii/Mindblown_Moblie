package com.example.mindblown.network;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

import com.example.mindblown.dto.*;
import com.example.mindblown.models.AttendanceLog;

public interface ApiService {
    // Authentication endpoints
    @POST("register")
    Call<MessageResponse> registerUser(@Body RegisterRequest registerRequest);

    @POST("login")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);



    @POST("chat/curhat")
    Call<ChatResponse> chatWithAi(
            @Header("x-auth-token") String token, // Kita kirim token lewat header
            @Body ChatRequest chatRequest);

    @POST("/emotion/analyze")
    Call<EmotionResponse> analyzeEmotion(
            @Header("x-auth-token") String token,
            @Body EmotionRequest emotionRequest);

    @GET("attendance/history")
    Call<List<AttendanceLog>> getAttendanceHistory(
            @Header("x-auth-token") String token
    );

    // Ambil data profil terbaru
    @GET("users/me")
    Call<UserResponse> getMyProfile(@Header("x-auth-token") String token);

    // Update profil
    @PUT("users/profile")
    Call<MessageResponse> updateProfile(
                                         @Header("x-auth-token") String token,
                                         @Body UpdateProfileRequest request
    );
}
