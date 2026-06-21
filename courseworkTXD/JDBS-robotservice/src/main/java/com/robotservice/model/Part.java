package com.robotservice.model;

import java.math.BigDecimal;

public class Part {
    private int id;
    private String name;
    private BigDecimal price;
    private int quantity;

    public Part() {}

    public Part(int id, String name, BigDecimal price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public Part(String name, BigDecimal price, int quantity) {
        this(0, name, price, quantity);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    @Override
    public String toString() {
        return String.format("Part{id=%d, name='%s', price=%.2f, qty=%d}", id, name, price, quantity);
    }
}