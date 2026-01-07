package com.example.multithreading;

public class TaskResult {
    private final String taskId;
    private final String url;
    private final String title;
    private final int statusCode;
    private final long processingTime;

    public TaskResult(String taskId, String url, String title, int statusCode, long processingTime) {
        this.taskId = taskId;
        this.url = url;
        this.title = title;
        this.statusCode = statusCode;
        this.processingTime = processingTime;
    }

    public String getTaskId() { return taskId; }
    public String getUrl() { return url; }
    public String getTitle() { return title; }
    public int getStatusCode() { return statusCode; }
    public long getProcessingTime() { return processingTime; }

    @Override
    public String toString() {
        return String.format("TaskResult{taskId='%s', url='%s', title='%s', statusCode=%d, processingTime=%d ms}",
                taskId, url, title, statusCode, processingTime);
    }
}