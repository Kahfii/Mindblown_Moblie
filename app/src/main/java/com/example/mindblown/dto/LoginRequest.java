package com.example.mindblown.dto;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {
    @SerializedName("emailOrUsername")
    private String emailOrUsername;

    @SerializedName("password")
    private String password;

    // Buat constructor
    public LoginRequest(String emailOrUsername, String password) {
        this.emailOrUsername = emailOrUsername;
        this.password = password;
    }

    // Getters
    public String getEmailOrUsername() {
        return emailOrUsername;
    }

    public String getPassword() {
        return password;
    }

    // Setters
    public void setEmailOrUsername(String emailOrUsername) {
        this.emailOrUsername = emailOrUsername;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
