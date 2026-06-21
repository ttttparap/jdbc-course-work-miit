package com.robotservice.model;

public class Owner {
    private int id;
    private String passport;
    private String lastName;
    private String firstName;
    private String middleName;

    public Owner() {}

    public Owner(int id, String passport, String lastName, String firstName, String middleName) {
        this.id = id;
        this.passport = passport;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
    }

    public Owner(String passport, String lastName, String firstName, String middleName) {
        this(0, passport, lastName, firstName, middleName);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPassport() { return passport; }
    public void setPassport(String passport) { this.passport = passport; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    @Override
    public String toString() {
        return String.format("Owner{id=%d, passport='%s', name='%s %s %s'}",
                id, passport, lastName, firstName, middleName);
    }
}