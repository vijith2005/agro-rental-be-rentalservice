package com.agroconnect.rental.dto;

import com.agroconnect.rental.entity.RentalStatus;
import jakarta.validation.constraints.NotNull;

public record RentalStatusRequest(
        @NotNull RentalStatus status,
        String note
) {
}
