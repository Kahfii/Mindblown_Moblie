package com.example.mindblown.dto;

import com.google.gson.annotations.SerializedName;

public class EmotionResponse {
    @SerializedName("original_text")
    private String originalText;

    @SerializedName("detected_emotion")
    private String detectedEmotion;

    public String getDetectedEmotion() {
        return detectedEmotion;
    }

    public String getOriginalText() {
        return originalText;
    }
}
