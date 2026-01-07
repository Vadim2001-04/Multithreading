package com.example.multithreading;

public class UrlResult {
    private final String url;
    private final int statusCode;
    private final long responseTime;
    private final String error;

    public UrlResult(String url, int statusCode, long responseTime, String error) {
        this.url = url;
        this.statusCode = statusCode;
        this.responseTime = responseTime;
        this.error = error;
    }

    public String getUrl() {
        return url;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public long getResponseTime() {
        return responseTime;
    }

    public String getError() {
        return error;
    }

    public boolean hasError() {
        return error != null;
    }

    @Override
    public String toString() {
        if (hasError()) {
            return String.format("URL: %s | Status: ERROR | Time: %d ms | Error: %s",
                    url, responseTime, error);
        } else {
            return String.format("URL: %s | Status: %d | Time: %d ms",
                    url, statusCode, responseTime);
        }
    }
}