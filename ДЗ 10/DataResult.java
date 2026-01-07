package com.example.multithreading;

public class DataResult {
    private final String id;
    private final String name;
    private final double price;
    private final double rate;
    private final String currency;

    public DataResult(String id, String name, double price, double rate, String currency) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.rate = rate;
        this.currency = currency;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public double getRate() {
        return rate;
    }

    public String getCurrency() {
        return currency;
    }

    public double getConvertedPrice() {
        return price * rate;
    }

    @Override
    public String toString() {
        return String.format("DataResult{id='%s', name='%s', price=%.2f, rate=%.4f, currency='%s', converted=%.2f}",
                id, name, price, rate, currency, getConvertedPrice());
    }
}