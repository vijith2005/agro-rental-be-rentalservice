package com.agroconnect.rental.dto;

import com.agroconnect.rental.entity.DamageReportStatus;
import java.time.LocalDateTime;
import java.util.List;

public record DamageReportResponse(
        String id,
        String rentalId,
        String rentalEquipmentId,
        String rentalEquipmentName,
        String severity,
        String description,
        List<String> photoUrls,
        String photoUrl,
        DamageReportStatus status,
        LocalDateTime reportedAt,
        String reportedById,
        String reportedByName,
        LocalDateTime resolvedAt,
        String resolvedById,
        String resolvedByName,
        String resolutionNote
) {
}
