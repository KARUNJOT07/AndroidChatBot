package com.example.androidchatbot.models;

public class Message {
    private String content;
    private boolean isUserMessage;
    private long timestamp;

    public Message(String content, boolean isUserMessage, long timestamp) {
        this.content = content;
        this.isUserMessage = isUserMessage;
        this.timestamp = timestamp;
    }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public boolean isUserMessage() { return isUserMessage; }
    public void setUserMessage(boolean userMessage) { isUserMessage = userMessage; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}