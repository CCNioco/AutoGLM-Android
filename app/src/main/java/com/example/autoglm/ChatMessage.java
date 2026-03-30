package com.example.autoglm;

/**
 * 聊天消息数据类
 */
public class ChatMessage {
    public static final int TYPE_USER = 1;
    public static final int TYPE_ASSISTANT = 2;

    private int type;
    private String content;
    private long timestamp;

    public ChatMessage(int type, String content) {
        this.type = type;
        this.content = content;
        this.timestamp = System.currentTimeMillis();
    }

    public ChatMessage(int type, String content, long timestamp) {
        this.type = type;
        this.content = content;
        this.timestamp = timestamp;
    }

    public int getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isUser() {
        return type == TYPE_USER;
    }
}
