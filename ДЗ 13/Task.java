package com.example.multithreading;

public class Task {
    private final String id;
    private final String url;
    private final long timestamp;

    public Task(String url) {
        this.id = "task-" + System.currentTimeMillis() + "-" + Thread.currentThread().getId();
        this.url = url;
        this.timestamp = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public String getUrl() { return url; }
    public long getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("Task{id='%s', url='%s', timestamp=%d}", id, url, timestamp);
    }
}