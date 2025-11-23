package com.example.mindblown.models;

public class ChatMessage {
    private String message;
    private boolean isUser; // true jika pengirim adalah User, false jika AI
    private String timestamp; // Opsional, bisa dikembangkan nanti

    public ChatMessage(String message, boolean isUser) {
        this.message = message;
        this.isUser = isUser;
    }

    public String getMessage() {
        return message;
    }

    public boolean isUser() {
        return isUser;
    }
}