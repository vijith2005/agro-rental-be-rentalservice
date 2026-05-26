package com.agroconnect.rental.controller;

import com.agroconnect.rental.dto.ApproveRentalRequest;
import com.agroconnect.rental.dto.CreateRentalRequest;
import com.agroconnect.rental.dto.DamageReportRequest;
import com.agroconnect.rental.dto.RentalResponse;
import com.agroconnect.rental.dto.RentalStatusRequest;
import com.agroconnect.rental.dto.ScheduleRentalRequest;
import com.agroconnect.rental.dto.ReturnPickupAssignmentRequest;
import com.agroconnect.rental.dto.UsageLogRequest;
import com.agroconnect.rental.service.RentalService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @PostMapping({"", "/"})
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ResponseEntity<RentalResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateRentalRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rentalService.createRental(authentication, request));
    }

    @PutMapping({"/{id}/approve", "/{id}/approve/"})
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<RentalResponse> approve(
            @PathVariable String id,
            Authentication authentication,
            @RequestBody(required = false) ApproveRentalRequest request
    ) {
        return ResponseEntity.ok(rentalService.approveRental(id, authentication, request));
    }

    @PutMapping({"/{id}/schedule", "/{id}/schedule/"})
    @PreAuthorize("hasAnyRole('OWNER', 'AGENT', 'ADMIN')")
    public ResponseEntity<RentalResponse> schedule(
            @PathVariable String id,
            Authentication authentication,
            @Valid @RequestBody ScheduleRentalRequest request
    ) {
        return ResponseEntity.ok(rentalService.scheduleRental(id, authentication, request));
    }

    @PutMapping({"/{id}/return-assignment", "/{id}/return-assignment/"})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RentalResponse> assignReturnPickup(
            @PathVariable String id,
            Authentication authentication,
            @Valid @RequestBody ReturnPickupAssignmentRequest request
    ) {
        return ResponseEntity.ok(rentalService.assignReturnPickup(id, authentication, request));
    }

    @PutMapping({"/{id}/status", "/{id}/status/"})
    @PreAuthorize("hasAnyRole('FARMER', 'OWNER', 'AGENT', 'ADMIN')")
    public ResponseEntity<RentalResponse> updateStatus(
            @PathVariable String id,
            Authentication authentication,
            @Valid @RequestBody RentalStatusRequest request
    ) {
        return ResponseEntity.ok(rentalService.updateStatus(id, authentication, request));
    }

    @GetMapping({"/farmer/{farmerId}", "/farmer/{farmerId}/"})
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ResponseEntity<List<RentalResponse>> getByFarmer(
            @PathVariable String farmerId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(rentalService.getRentalsForFarmer(farmerId, authentication));
    }

    @GetMapping({"/owner/{ownerId}", "/owner/{ownerId}/"})
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<List<RentalResponse>> getByOwner(
            @PathVariable String ownerId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(rentalService.getRentalsForOwner(ownerId, authentication));
    }

    @GetMapping({"/agent/{agentId}", "/agent/{agentId}/"})
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    public ResponseEntity<List<RentalResponse>> getByAgent(
            @PathVariable String agentId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(rentalService.getRentalsForAgent(agentId, authentication));
    }

    @PostMapping({"/{id}/usage-log", "/{id}/usage-log/"})
    @PreAuthorize("hasAnyRole('FARMER', 'OWNER', 'AGENT', 'ADMIN')")
    public ResponseEntity<RentalResponse> addUsageLog(
            @PathVariable String id,
            Authentication authentication,
            @RequestBody UsageLogRequest request
    ) {
        return ResponseEntity.ok(rentalService.addUsageLog(id, authentication, request));
    }

    @PostMapping({"/{id}/damage-report", "/{id}/damage-report/"})
    @PreAuthorize("hasAnyRole('FARMER', 'OWNER', 'AGENT', 'ADMIN')")
    public ResponseEntity<RentalResponse> addDamageReport(
            @PathVariable String id,
            Authentication authentication,
            @Valid @RequestBody DamageReportRequest request
    ) {
        return ResponseEntity.ok(rentalService.addDamageReport(id, authentication, request));
    }

    @GetMapping({"/{id}", "/{id}/"})
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RentalResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(rentalService.getRentalById(id));
    }

    @GetMapping({"", "/"})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RentalResponse>> getAll() {
        return ResponseEntity.ok(rentalService.getAllRentals());
    }
}
