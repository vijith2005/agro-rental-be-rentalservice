package com.agroconnect.rental.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class UsageLogEntry {

    private String id;
    private String details;
    private Integer machineHours;
    private Double fuelLevel;
    private Double acresCovered;
    private LocalDateTime loggedAt;
    private String loggedById;
    private String loggedByName;

    public UsageLogEntry() {
    }

    public UsageLogEntry(
            String id,
            String details,
            Integer machineHours,
            Double fuelLevel,
            Double acresCovered,
            LocalDateTime loggedAt,
            String loggedById,
            String loggedByName
    ) {
        this.id = id;
        this.details = details;
        this.machineHours = machineHours;
        this.fuelLevel = fuelLevel;
        this.acresCovered = acresCovered;
        this.loggedAt = loggedAt;
        this.loggedById = loggedById;
        this.loggedByName = loggedByName;
    }

    public static UsageLogEntry create(String details, Integer machineHours, Double fuelLevel, Double acresCovered, String loggedById, String loggedByName) {
        UsageLogEntry entry = new UsageLogEntry();
        entry.setId("usage-" + UUID.randomUUID());
        entry.setDetails(details);
        entry.setMachineHours(machineHours);
        entry.setFuelLevel(fuelLevel);
        entry.setAcresCovered(acresCovered);
        entry.setLoggedAt(LocalDateTime.now());
        entry.setLoggedById(loggedById);
        entry.setLoggedByName(loggedByName);
        return entry;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Integer getMachineHours() {
        return machineHours;
    }

    public void setMachineHours(Integer machineHours) {
        this.machineHours = machineHours;
    }

    public Double getFuelLevel() {
        return fuelLevel;
    }

    public void setFuelLevel(Double fuelLevel) {
        this.fuelLevel = fuelLevel;
    }

    public Double getAcresCovered() {
        return acresCovered;
    }

    public void setAcresCovered(Double acresCovered) {
        this.acresCovered = acresCovered;
    }

    public LocalDateTime getLoggedAt() {
        return loggedAt;
    }

    public void setLoggedAt(LocalDateTime loggedAt) {
        this.loggedAt = loggedAt;
    }

    public String getLoggedById() {
        return loggedById;
    }

    public void setLoggedById(String loggedById) {
        this.loggedById = loggedById;
    }

    public String getLoggedByName() {
        return loggedByName;
    }

    public void setLoggedByName(String loggedByName) {
        this.loggedByName = loggedByName;
    }
}
