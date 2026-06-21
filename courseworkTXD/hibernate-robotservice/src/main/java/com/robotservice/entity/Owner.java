package com.robotservice.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "owner", schema = "detroit")
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_owner")
    private Integer id;

    @Column(name = "passport", nullable = false, length = 20, unique = true)
    private String passport;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "middle_name", length = 50)
    private String middleName;

    protected Owner() {}

    public Owner(String passport, String lastName, String firstName, String middleName) {
        this.passport = passport;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getPassport() { return passport; }
    public void setPassport(String passport) { this.passport = passport; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Owner v)) return false;
        return Objects.equals(passport, v.passport);
    }

    @Override
    public int hashCode() { return Objects.hashCode(passport); }

    @Override
    public String toString() {
        return String.format("Owner{id=%d, passport='%s', name='%s %s %s'}",
                id, passport, lastName, firstName, middleName);
    }
}