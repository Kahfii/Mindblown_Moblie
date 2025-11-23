package com.example.mindblown.dto;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("token")
    private String token;

    @SerializedName("msg")
    private String msg;

    @SerializedName("user_id")
    private String userId;

    // Constructor
    public LoginResponse() {
    }

    // Getters
    public String getToken() {
        return token;
    }

    public String getMsg() {
        return msg;
    }

    public String getUserId() {
        return userId;
    }

    // Setters
    public void setToken(String token) {
        this.token = token;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}