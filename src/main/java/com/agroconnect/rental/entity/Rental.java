package com.agroconnect.rental.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "rentals")
public class Rental {

    @Id
    private String id;
    private String equipmentId;
    private String equipmentName;
    private String ownerId;
    private String ownerName;
    private String farmerId;
    private String farmerName;
    private String agentId;
    private String agentName;
    private String returnAgentId;
    private String returnAgentName;
    private String pickupLocation;
    private String deliveryLocation;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer dailyRate;
    private Integer totalAmount;
    private String paymentMethod;
    private String notes;
    private String approvalNote;
    private RentalStatus status;
    private RentalSchedule schedule;
    private List<UsageLogEntry> usageLogs = new ArrayList<>();
    private List<DamageReportEntry> damageReports = new ArrayList<>();
    private LocalDateTime requestedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Version
    private Long version;

    public Rental() {
    }

    public Rental(
            String id,
            String equipmentId,
            String equipmentName,
            String ownerId,
            String ownerName,
            String farmerId,
            String farmerName,
            String agentId,
            String agentName,
            String returnAgentId,
            String returnAgentName,
            String pickupLocation,
            String deliveryLocation,
            LocalDate startDate,
            LocalDate endDate,
            Integer dailyRate,
            Integer totalAmount,
            String paymentMethod,
            String notes,
            String approvalNote,
            RentalStatus status,
            RentalSchedule schedule,
            List<UsageLogEntry> usageLogs,
            List<DamageReportEntry> damageReports,
            LocalDateTime requestedAt,
            LocalDateTime approvedAt,
            LocalDateTime paidAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Long version
    ) {
        this.id = id;
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.farmerId = farmerId;
        this.farmerName = farmerName;
        this.agentId = agentId;
        this.agentName = agentName;
        this.returnAgentId = returnAgentId;
        this.returnAgentName = returnAgentName;
        this.pickupLocation = pickupLocation;
        this.deliveryLocation = deliveryLocation;
        this.startDate = startDate;
        this.endDate = endDate;
        this.dailyRate = dailyRate;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
        this.approvalNote = approvalNote;
        this.status = status;
        this.schedule = schedule;
        this.usageLogs = usageLogs == null ? new ArrayList<>() : usageLogs;
        this.damageReports = damageReports == null ? new ArrayList<>() : damageReports;
        this.requestedAt = requestedAt;
        this.approvedAt = approvedAt;
        this.paidAt = paidAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(String equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(String farmerId) {
        this.farmerId = farmerId;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public void setFarmerName(String farmerName) {
        this.farmerName = farmerName;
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

    public String getReturnAgentId() {
        return returnAgentId;
    }

    public void setReturnAgentId(String returnAgentId) {
        this.returnAgentId = returnAgentId;
    }

    public String getReturnAgentName() {
        return returnAgentName;
    }

    public void setReturnAgentName(String returnAgentName) {
        this.returnAgentName = returnAgentName;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Integer getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(Integer dailyRate) {
        this.dailyRate = dailyRate;
    }

    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getApprovalNote() {
        return approvalNote;
    }

    public void setApprovalNote(String approvalNote) {
        this.approvalNote = approvalNote;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public void setStatus(RentalStatus status) {
        this.status = status;
    }

    public RentalSchedule getSchedule() {
        return schedule;
    }

    public void setSchedule(RentalSchedule schedule) {
        this.schedule = schedule;
    }

    public List<UsageLogEntry> getUsageLogs() {
        return usageLogs;
    }

    public void setUsageLogs(List<UsageLogEntry> usageLogs) {
        this.usageLogs = usageLogs == null ? new ArrayList<>() : usageLogs;
    }

    public List<DamageReportEntry> getDamageReports() {
        return damageReports;
    }

    public void setDamageReports(List<DamageReportEntry> damageReports) {
        this.damageReports = damageReports == null ? new ArrayList<>() : damageReports;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
