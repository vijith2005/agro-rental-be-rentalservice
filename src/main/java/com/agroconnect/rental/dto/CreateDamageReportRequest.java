package com.agroconnect.rental.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record CreateDamageReportRequest(
        @NotBlank String rentalId,
        @NotBlank String severity,
        String description,
        String photoUrl,
        List<String> photoUrls
) {
}
