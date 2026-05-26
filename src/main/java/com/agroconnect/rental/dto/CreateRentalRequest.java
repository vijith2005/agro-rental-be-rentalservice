package com.agroconnect.rental.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record CreateRentalRequest(
        @NotBlank String equipmentId,
        @NotBlank String equipmentName,
        @NotBlank String ownerId,
        @NotBlank String ownerName,
        String farmerName,
        String pickupLocation,
        String deliveryLocation,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @NotNull LocalDate startDate,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @NotNull LocalDate endDate,
        @NotNull @Positive Integer dailyRate,
        Integer totalAmount,
        String paymentMethod,
        String notes
) {
}
