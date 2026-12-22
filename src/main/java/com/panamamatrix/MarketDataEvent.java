package com.panamamatrix;

public class MarketDataEvent {

    private String symbol;
    private double price;

    public void set(String symbol, double price) {
        this.symbol = symbol;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }
}











































