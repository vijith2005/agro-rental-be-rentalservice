package com.agroconnect.rental.entity;

import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "dispute_tickets")
public class DisputeTicketRecord {

    @Id
    private String id;
    private String rentalId;
    private String rentalEquipmentId;
    private String rentalEquipmentName;
    private String subject;
    private String description;
    private TicketStatus status;
    private String createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private String resolvedById;
    private String resolvedByName;
    private String resolutionNote;

    public DisputeTicketRecord() {
    }

    public DisputeTicketRecord(
            String id,
            String rentalId,
            String rentalEquipmentId,
            String rentalEquipmentName,
            String subject,
            String description,
            TicketStatus status,
            String createdById,
            String createdByName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime resolvedAt,
            String resolvedById,
            String resolvedByName,
            String resolutionNote
    ) {
        this.id = id;
        this.rentalId = rentalId;
        this.rentalEquipmentId = rentalEquipmentId;
        this.rentalEquipmentName = rentalEquipmentName;
        this.subject = subject;
        this.description = description;
        this.status = status;
        this.createdById = createdById;
        this.createdByName = createdByName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
        this.resolvedById = resolvedById;
        this.resolvedByName = resolvedByName;
        this.resolutionNote = resolutionNote;
    }

    public static DisputeTicketRecord create(
            String rentalId,
            String rentalEquipmentId,
            String rentalEquipmentName,
            String subject,
            String description,
            String createdById,
            String createdByName
    ) {
        DisputeTicketRecord ticket = new DisputeTicketRecord();
        ticket.setId("ticket-" + UUID.randomUUID());
        ticket.setRentalId(rentalId);
        ticket.setRentalEquipmentId(rentalEquipmentId);
        ticket.setRentalEquipmentName(rentalEquipmentName);
        ticket.setSubject(subject);
        ticket.setDescription(description);
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCreatedById(createdById);
        ticket.setCreatedByName(createdByName);
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        return ticket;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRentalId() {
        return rentalId;
    }

    public void setRentalId(String rentalId) {
        this.rentalId = rentalId;
    }

    public String getRentalEquipmentId() {
        return rentalEquipmentId;
    }

    public void setRentalEquipmentId(String rentalEquipmentId) {
        this.rentalEquipmentId = rentalEquipmentId;
    }

    public String getRentalEquipmentName() {
        return rentalEquipmentName;
    }

    public void setRentalEquipmentName(String rentalEquipmentName) {
        this.rentalEquipmentName = rentalEquipmentName;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public String getCreatedById() {
        return createdById;
    }

    public void setCreatedById(String createdById) {
        this.createdById = createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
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

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getResolvedById() {
        return resolvedById;
    }

    public void setResolvedById(String resolvedById) {
        this.resolvedById = resolvedById;
    }

    public String getResolvedByName() {
        return resolvedByName;
    }

    public void setResolvedByName(String resolvedByName) {
        this.resolvedByName = resolvedByName;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote;
    }
}
