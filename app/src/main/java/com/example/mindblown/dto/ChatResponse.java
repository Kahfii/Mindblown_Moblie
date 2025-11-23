package com.example.mindblown.dto;

import com.google.gson.annotations.SerializedName;

public class ChatResponse {
    @SerializedName("reply")
    private String reply;

    public String getReply() {
        return reply;
    }
}