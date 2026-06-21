package com.robotservice.model;

public class Robot {
    private int id;
    private int ownerId;
    private String model;
    private String serialNumber;
    private String firmwareVersion;
    private String manufacturer;

    public Robot() {}

    public Robot(int id, int ownerId, String model, String serialNumber,
                 String firmwareVersion, String manufacturer) {
        this.id = id;
        this.ownerId = ownerId;
        this.model = model;
        this.serialNumber = serialNumber;
        this.firmwareVersion = firmwareVersion;
        this.manufacturer = manufacturer;
    }

    public Robot(int ownerId, String model, String serialNumber,
                 String firmwareVersion, String manufacturer) {
        this(0, ownerId, model, serialNumber, firmwareVersion, manufacturer);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public String getFirmwareVersion() { return firmwareVersion; }
    public void setFirmwareVersion(String firmwareVersion) { this.firmwareVersion = firmwareVersion; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    @Override
    public String toString() {
        return String.format("Robot{id=%d, ownerId=%d, model='%s', serial='%s'}",
                id, ownerId, model, serialNumber);
    }
}