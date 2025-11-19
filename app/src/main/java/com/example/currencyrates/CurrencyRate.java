package com.example.currencyrates;

public class CurrencyRate {

    private String code;
    private double rate;
    private String name;

    public CurrencyRate(String code, double rate, String name) {
        this.code = code;
        this.rate = rate;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public double getRate() {
        return rate;
    }

    public String getName() {
        return name;
    }

    // For displaying in the ListView: "EUR - 0.9321"
    public String toDisplayString() {
        // 4 decimal places
        return code + " - " + String.format("%.4f", rate);
    }
}
