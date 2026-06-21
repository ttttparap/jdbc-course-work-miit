package com.robotservice.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "robot", schema = "detroit")
public class Robot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_robot")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_owner", nullable = false)
    private Owner owner;

    @Column(name = "model", nullable = false, length = 100)
    private String model;

    @Column(name = "serial_number", nullable = false, length = 50, unique = true)
    private String serialNumber;

    @Column(name = "firmware_version", nullable = false, length = 50)
    private String firmwareVersion;

    @Column(name = "manufacturer", nullable = false, length = 100)
    private String manufacturer;

    @OneToMany(mappedBy = "robot", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Service> services = new ArrayList<>();

    protected Robot() {}

    public Robot(Owner owner, String model, String serialNumber, String firmwareVersion, String manufacturer) {
        this.owner = owner;
        this.model = model;
        this.serialNumber = serialNumber;
        this.firmwareVersion = firmwareVersion;
        this.manufacturer = manufacturer;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Owner getOwner() { return owner; }
    public void setOwner(Owner owner) { this.owner = owner; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public String getFirmwareVersion() { return firmwareVersion; }
    public void setFirmwareVersion(String firmwareVersion) { this.firmwareVersion = firmwareVersion; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public List<Service> getServices() { return services; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Robot v)) return false;
        return Objects.equals(serialNumber, v.serialNumber);
    }

    @Override
    public int hashCode() { return Objects.hashCode(serialNumber); }

    @Override
    public String toString() {
        return String.format("Robot{id=%d, model='%s', serial='%s', firmware='%s', manufacturer='%s'}",
                id, model, serialNumber, firmwareVersion, manufacturer);
    }
}