package com.agroconnect.rental.entity;

import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "rental_messages")
public class RentalMessageEntry {

    @Id
    private String id;
    private String rentalId;
    private String senderId;
    private String senderName;
    private String senderRole;
    private String text;
    private LocalDateTime createdAt;

    public RentalMessageEntry() {
    }

    public RentalMessageEntry(
            String id,
            String rentalId,
            String senderId,
            String senderName,
            String senderRole,
            String text,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.rentalId = rentalId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderRole = senderRole;
        this.text = text;
        this.createdAt = createdAt;
    }

    public static RentalMessageEntry create(
            String rentalId,
            String senderId,
            String senderName,
            String senderRole,
            String text
    ) {
        RentalMessageEntry message = new RentalMessageEntry();
        message.setId("message-" + UUID.randomUUID());
        message.setRentalId(rentalId);
        message.setSenderId(senderId);
        message.setSenderName(senderName);
        message.setSenderRole(senderRole);
        message.setText(text);
        message.setCreatedAt(LocalDateTime.now());
        return message;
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

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderRole() {
        return senderRole;
    }

    public void setSenderRole(String senderRole) {
        this.senderRole = senderRole;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
