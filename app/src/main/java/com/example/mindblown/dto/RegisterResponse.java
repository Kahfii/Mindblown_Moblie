package com.example.mindblown.dto;

import com.google.gson.annotations.SerializedName;

public class RegisterResponse {
    @SerializedName("msg")
    private String msg;

    // Buat Getter
    public String getMsg() {
        return msg;
    }
}
