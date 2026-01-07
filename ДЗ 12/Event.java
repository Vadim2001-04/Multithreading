package com.example.multithreading;

import java.time.LocalDateTime;

public class Event {
    private final String id;
    private final String type;
    private final String message;
    private final LocalDateTime timestamp;
    private final String userId;

    public Event(String id, String type, String message, String userId) {
        this.id = id;
        this.type = type;
        this.message = message;
        this.userId = userId;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getUserId() { return userId; }

    @Override
    public String toString() {
        return String.format("Event{id='%s', type='%s', message='%s', userId='%s', timestamp=%s}",
                id, type, message, userId, timestamp);
    }
}