package com.robotservice.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Service {
    private int id;
    private int robotId;
    private int malfunctionId;
    private int technicianId;
    private int partId;
    private String failureReason;
    private BigDecimal totalCost;
    private LocalDate warrantyEndDate;

    public Service() {}

    public Service(int id, int robotId, int malfunctionId, int technicianId, int partId,
                   String failureReason, BigDecimal totalCost, LocalDate warrantyEndDate) {
        this.id = id;
        this.robotId = robotId;
        this.malfunctionId = malfunctionId;
        this.technicianId = technicianId;
        this.partId = partId;
        this.failureReason = failureReason;
        this.totalCost = totalCost;
        this.warrantyEndDate = warrantyEndDate;
    }

    public Service(int robotId, int malfunctionId, int technicianId, int partId,
                   String failureReason, BigDecimal totalCost, LocalDate warrantyEndDate) {
        this(0, robotId, malfunctionId, technicianId, partId, failureReason, totalCost, warrantyEndDate);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRobotId() { return robotId; }
    public void setRobotId(int robotId) { this.robotId = robotId; }
    public int getMalfunctionId() { return malfunctionId; }
    public void setMalfunctionId(int malfunctionId) { this.malfunctionId = malfunctionId; }
    public int getTechnicianId() { return technicianId; }
    public void setTechnicianId(int technicianId) { this.technicianId = technicianId; }
    public int getPartId() { return partId; }
    public void setPartId(int partId) { this.partId = partId; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public LocalDate getWarrantyEndDate() { return warrantyEndDate; }
    public void setWarrantyEndDate(LocalDate warrantyEndDate) { this.warrantyEndDate = warrantyEndDate; }

    @Override
    public String toString() {
        return String.format("Service{id=%d, robot=%d, cost=%.2f, warranty=%s}",
                id, robotId, totalCost, warrantyEndDate);
    }
}