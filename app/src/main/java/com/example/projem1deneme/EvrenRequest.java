package com.example.projem1deneme;

import java.util.List;

public class EvrenRequest {
    public String model;
    public List<Message> messages;
    public int max_tokens;

    public static class Message {
        public String role;
        public String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}
