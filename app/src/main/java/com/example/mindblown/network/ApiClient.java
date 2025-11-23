package com.example.mindblown.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // INGAT: Ganti ke 10.0.2.2 untuk emulator
    private static final String BASE_URL = "http://10.0.2.2:5000/";

    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            // Buat logging interceptor untuk debugging
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Tambahkan interceptor ke OkHttpClient
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .build();

            // Bangun Retrofit
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient) // Gunakan OkHttpClient yang sudah ada logging
                    .addConverterFactory(GsonConverterFactory.create()) // Gunakan Gson
                    .build();
        }
        return retrofit;
    }

    // Helper mudah untuk mendapatkan ApiService
    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}