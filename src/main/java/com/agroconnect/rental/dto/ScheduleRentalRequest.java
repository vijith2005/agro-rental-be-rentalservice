package com.agroconnect.rental.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;

public record ScheduleRentalRequest(
        LocalDateTime pickupDateTime,
        LocalDateTime deliveryDateTime,
        LocalDateTime returnDateTime,
        @NotBlank String agentId,
        String agentName,
        String deliveryLocation,
        String routeNote
) {
}
