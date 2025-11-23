package com.example.mindblown.models;

import com.google.gson.annotations.SerializedName;

public class AttendanceLog {
    @SerializedName("_id")
    private String id;

    @SerializedName("originalText")
    private String originalText;

    @SerializedName("detectedEmotion")
    private String detectedEmotion;

    @SerializedName("createdAt")
    private String createdAt;

    public String getDetectedEmotion() {
        return detectedEmotion;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getOriginalText() {
        return originalText;
    }
}
