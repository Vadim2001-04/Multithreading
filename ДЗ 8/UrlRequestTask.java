package com.example.multithreading;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class UrlRequestTask implements Runnable {
    private final String url;
    private final UrlResultCollector collector;
    private final HttpClient httpClient;

    public UrlRequestTask(String url, UrlResultCollector collector) {
        this.url = url;
        this.collector = collector;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Override
    public void run() {
        long startTime = System.currentTimeMillis();
        int statusCode = -1;
        String error = null;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());
            statusCode = response.statusCode();
        } catch (IOException e) {
            error = "IO Error: " + e.getMessage();
        } catch (InterruptedException e) {
            error = "Interrupted: " + e.getMessage();
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            error = "Error: " + e.getMessage();
        }

        long responseTime = System.currentTimeMillis() - startTime;

        collector.addResult(url, statusCode, responseTime, error);
    }
}