package com.agroconnect.rental.dto;

import com.agroconnect.rental.entity.TicketStatus;
import java.time.LocalDateTime;

public record TicketResponse(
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
}
