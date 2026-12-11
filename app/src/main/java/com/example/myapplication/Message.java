package com.example.myapplication;

public class Message {
    public String id;
    public String senderId;
    public String text;
    public long timestamp;
    public boolean isEdited;
    public boolean isDeleted;

    public Message() {
        // Пустой конструктор обязателен для Firebase
    }

    public Message(String id, String senderId, String text, long timestamp) {
        this.id = id;
        this.senderId = senderId;
        this.text = text;
        this.timestamp = timestamp;
        this.isEdited = false;
        this.isDeleted = false;
    }
}