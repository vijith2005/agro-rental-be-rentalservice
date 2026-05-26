package com.agroconnect.rental.dto;

import com.agroconnect.rental.entity.DamageReportEntry;
import com.agroconnect.rental.entity.RentalSchedule;
import com.agroconnect.rental.entity.RentalStatus;
import com.agroconnect.rental.entity.UsageLogEntry;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record RentalResponse(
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
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        LocalDate startDate,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        LocalDate endDate,
        Integer durationDays,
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
        LocalDateTime updatedAt
) {
}
