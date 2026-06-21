package com.robotservice.model;

public class Malfunction {
    private int id;
    private String description;
    private String type;

    public Malfunction() {}

    public Malfunction(int id, String description, String type) {
        this.id = id;
        this.description = description;
        this.type = type;
    }

    public Malfunction(String description, String type) {
        this(0, description, type);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() {
        return String.format("Malfunction{id=%d, desc='%s', type='%s'}", id, description, type);
    }
}