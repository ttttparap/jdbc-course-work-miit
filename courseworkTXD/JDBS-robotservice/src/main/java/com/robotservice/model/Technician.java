package com.robotservice.model;

public class Technician {
    private int id;
    private String lastName;
    private String firstName;
    private String middleName;
    private String specialization;

    public Technician() {}

    public Technician(int id, String lastName, String firstName, String middleName, String specialization) {
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
        this.specialization = specialization;
    }

    public Technician(String lastName, String firstName, String middleName, String specialization) {
        this(0, lastName, firstName, middleName, specialization);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    @Override
    public String toString() {
        return String.format("Technician{id=%d, name='%s %s %s', spec='%s'}",
                id, lastName, firstName, middleName, specialization);
    }
}