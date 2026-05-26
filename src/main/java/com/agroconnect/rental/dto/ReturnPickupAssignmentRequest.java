package com.agroconnect.rental.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public record ReturnPickupAssignmentRequest(
        @NotBlank String agentId,
        String agentName,
        LocalDateTime returnDateTime,
        String routeNote
) {
}
