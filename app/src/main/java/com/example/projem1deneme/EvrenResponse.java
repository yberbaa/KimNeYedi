package com.example.projem1deneme;

import java.util.List;

public class EvrenResponse {
    public List<Choice> choices;

    public static class Choice {
        public Message message;
    }

    public static class Message {
        public String content;
    }
}
