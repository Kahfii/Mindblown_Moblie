package com.example.mindblown.dto;

import com.google.gson.annotations.SerializedName;

public class UserResponse {
    @SerializedName("_id")
    private String id;

    @SerializedName("username")
    private String username;

    @SerializedName("email")
    private String email;

    @SerializedName("photo")
    private String photo;

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPhoto() { return photo; }
}