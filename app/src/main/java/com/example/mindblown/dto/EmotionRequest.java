package com.example.mindblown.dto;

import com.google.gson.annotations.SerializedName;

public class EmotionRequest {
    @SerializedName("text")
    private String text;

    public EmotionRequest(String text) {
        this.text = text;
    }
}
