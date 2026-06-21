package com.robotservice.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "malfunction", schema = "detroit")
public class Malfunction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_malfunction")
    private Integer id;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "type", columnDefinition = "TEXT")
    private String type;

    protected Malfunction() {}

    public Malfunction(String description, String type) {
        this.description = description;
        this.type = type;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Malfunction v)) return false;
        return Objects.equals(description, v.description) && Objects.equals(type, v.type);
    }

    @Override
    public int hashCode() { return Objects.hash(description, type); }

    @Override
    public String toString() {
        return String.format("Malfunction{id=%d, description='%s', type='%s'}", id, description, type);
    }
}