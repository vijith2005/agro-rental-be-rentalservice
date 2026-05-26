package com.agroconnect.rental.dto;

import java.time.LocalDateTime;

public record MessageResponse(
        String id,
        String rentalId,
        String senderId,
        String senderName,
        String senderRole,
        String text,
        LocalDateTime createdAt
) {
}
