package com.agroconnect.rental.controller;

import com.agroconnect.rental.dto.CreateDamageReportRequest;
import com.agroconnect.rental.dto.DamageReportResponse;
import com.agroconnect.rental.dto.ResolveDamageReportRequest;
import com.agroconnect.rental.service.DamageReportService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/damage-reports")
public class DamageReportController {

    private final DamageReportService damageReportService;

    public DamageReportController(DamageReportService damageReportService) {
        this.damageReportService = damageReportService;
    }

    @PostMapping({"", "/"})
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DamageReportResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateDamageReportRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(damageReportService.createDamageReport(authentication, request));
    }

    @GetMapping({"/{id}", "/{id}/"})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DamageReportResponse> getById(
            @PathVariable String id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(damageReportService.getDamageReport(id, authentication));
    }

    @PutMapping({"/{id}/resolve", "/{id}/resolve/"})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DamageReportResponse> resolve(
            @PathVariable String id,
            Authentication authentication,
            @RequestBody(required = false) ResolveDamageReportRequest request
    ) {
        return ResponseEntity.ok(damageReportService.resolveDamageReport(id, authentication, request));
    }
}
