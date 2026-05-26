package com.agroconnect.rental.dto;

import jakarta.validation.constraints.NotBlank;

public record MessageRequest(
        @NotBlank String rentalId,
        @NotBlank String text
) {
}
