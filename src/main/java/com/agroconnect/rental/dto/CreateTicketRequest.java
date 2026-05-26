package com.agroconnect.rental.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTicketRequest(
        @NotBlank String rentalId,
        @NotBlank String subject,
        @NotBlank String description
) {
}
