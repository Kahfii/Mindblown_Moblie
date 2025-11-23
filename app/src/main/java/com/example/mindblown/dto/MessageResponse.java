package com.example.mindblown.dto;

import com.google.gson.annotations.SerializedName;

public class MessageResponse {
    @SerializedName("msg")
    private String msg;

    // Constructor
    public MessageResponse() {
    }

    public MessageResponse(String msg) {
        this.msg = msg;
    }

    // Getter
    public String getMsg() {
        return msg;
    }

    // Setter
    public void setMsg(String msg) {
        this.msg = msg;
    }
}