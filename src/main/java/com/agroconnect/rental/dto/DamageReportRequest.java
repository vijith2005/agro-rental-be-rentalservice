package com.agroconnect.rental.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record DamageReportRequest(
        @NotBlank String severity,
        String description,
        String photoUrl,
        List<String> photoUrls
) {
}
