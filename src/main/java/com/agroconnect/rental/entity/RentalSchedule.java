package com.agroconnect.rental.entity;

import java.time.LocalDateTime;

public class RentalSchedule {

    private LocalDateTime pickupDateTime;
    private LocalDateTime deliveryDateTime;
    private LocalDateTime returnDateTime;
    private String agentId;
    private String agentName;
    private String deliveryLocation;
    private String routeNote;

    public RentalSchedule() {
    }

    public RentalSchedule(
            LocalDateTime pickupDateTime,
            LocalDateTime deliveryDateTime,
            LocalDateTime returnDateTime,
            String agentId,
            String agentName,
            String deliveryLocation,
            String routeNote
    ) {
        this.pickupDateTime = pickupDateTime;
        this.deliveryDateTime = deliveryDateTime;
        this.returnDateTime = returnDateTime;
        this.agentId = agentId;
        this.agentName = agentName;
        this.deliveryLocation = deliveryLocation;
        this.routeNote = routeNote;
    }

    public LocalDateTime getPickupDateTime() {
        return pickupDateTime;
    }

    public void setPickupDateTime(LocalDateTime pickupDateTime) {
        this.pickupDateTime = pickupDateTime;
    }

    public LocalDateTime getDeliveryDateTime() {
        return deliveryDateTime;
    }

    public void setDeliveryDateTime(LocalDateTime deliveryDateTime) {
        this.deliveryDateTime = deliveryDateTime;
    }

    public LocalDateTime getReturnDateTime() {
        return returnDateTime;
    }

    public void setReturnDateTime(LocalDateTime returnDateTime) {
        this.returnDateTime = returnDateTime;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public String getRouteNote() {
        return routeNote;
    }

    public void setRouteNote(String routeNote) {
        this.routeNote = routeNote;
    }
}
