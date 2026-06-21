package com.robotservice.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "technician", schema = "detroit")
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_technician")
    private Integer id;

    @Column(name = "specialization", nullable = false, length = 50)
    private String specialization;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "middle_name", length = 50)
    private String middleName;

    protected Technician() {}

    public Technician(String specialization, String lastName, String firstName, String middleName) {
        this.specialization = specialization;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Technician v)) return false;
        return Objects.equals(lastName, v.lastName) && Objects.equals(firstName, v.firstName);
    }

    @Override
    public int hashCode() { return Objects.hash(lastName, firstName); }

    @Override
    public String toString() {
        return String.format("Technician{id=%d, name='%s %s %s', spec='%s'}",
                id, lastName, firstName, middleName, specialization);
    }
}