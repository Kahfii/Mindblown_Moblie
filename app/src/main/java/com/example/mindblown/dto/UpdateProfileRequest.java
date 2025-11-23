package com.example.mindblown.dto;

import com.google.gson.annotations.SerializedName;

public class UpdateProfileRequest {
    @SerializedName("username")
    private String username;

    @SerializedName("photo")
    private String photoBase64;

    public UpdateProfileRequest(String username, String photoBase64) {
        this.username = username;
        this.photoBase64 = photoBase64;
    }
}