package com.robotservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "service", schema = "detroit")
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_service")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_robot", nullable = false)
    private Robot robot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_malfunction", nullable = false)
    private Malfunction malfunction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_technician", nullable = false)
    private Technician technician;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_part", nullable = false)
    private Part part;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "total_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "warranty_end_date", nullable = false)
    private LocalDate warrantyEndDate;

    protected Service() {}

    public Service(Robot robot, Malfunction malfunction, Technician technician, Part part,
                   String failureReason, BigDecimal totalCost, LocalDate warrantyEndDate) {
        this.robot = robot;
        this.malfunction = malfunction;
        this.technician = technician;
        this.part = part;
        this.failureReason = failureReason;
        this.totalCost = totalCost;
        this.warrantyEndDate = warrantyEndDate;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Robot getRobot() { return robot; }
    public void setRobot(Robot robot) { this.robot = robot; }
    public Malfunction getMalfunction() { return malfunction; }
    public void setMalfunction(Malfunction malfunction) { this.malfunction = malfunction; }
    public Technician getTechnician() { return technician; }
    public void setTechnician(Technician technician) { this.technician = technician; }
    public Part getPart() { return part; }
    public void setPart(Part part) { this.part = part; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public LocalDate getWarrantyEndDate() { return warrantyEndDate; }
    public void setWarrantyEndDate(LocalDate warrantyEndDate) { this.warrantyEndDate = warrantyEndDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Service v)) return false;
        return Objects.equals(id, v.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("Service{id=%d, robot=%s, malfunction=%s, cost=%.2f, warranty=%s}",
                id, robot.getModel(), malfunction.getDescription(), totalCost, warrantyEndDate);
    }
}