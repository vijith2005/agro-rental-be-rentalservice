package com.agroconnect.rental.dto;

public record UsageLogRequest(
        String details,
        Integer machineHours,
        Double fuelLevel,
        Double acresCovered
) {
}
