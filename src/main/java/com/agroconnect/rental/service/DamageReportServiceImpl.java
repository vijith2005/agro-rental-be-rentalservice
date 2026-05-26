package com.agroconnect.rental.service;

import com.agroconnect.rental.dto.CreateDamageReportRequest;
import com.agroconnect.rental.dto.DamageReportResponse;
import com.agroconnect.rental.dto.ResolveDamageReportRequest;
import com.agroconnect.rental.entity.DamageReportEntry;
import com.agroconnect.rental.entity.DamageReportRecord;
import com.agroconnect.rental.entity.DamageReportStatus;
import com.agroconnect.rental.entity.Rental;
import com.agroconnect.rental.exception.BadRequestException;
import com.agroconnect.rental.exception.ResourceNotFoundException;
import com.agroconnect.rental.repository.DamageReportRepository;
import com.agroconnect.rental.repository.RentalRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class DamageReportServiceImpl implements DamageReportService {

    private final RentalRepository rentalRepository;
    private final DamageReportRepository damageReportRepository;

    public DamageReportServiceImpl(RentalRepository rentalRepository, DamageReportRepository damageReportRepository) {
        this.rentalRepository = rentalRepository;
        this.damageReportRepository = damageReportRepository;
    }

    @Override
    public DamageReportResponse createDamageReport(Authentication authentication, CreateDamageReportRequest request) {
        if (request == null) {
            throw new BadRequestException("Damage report details are required");
        }

        Rental rental = findRentalById(request.rentalId());
        assertCanAccessRental(authentication, rental);

        DamageReportRecord report = DamageReportRecord.create(
                trim(request.rentalId()),
                rental.getEquipmentId(),
                rental.getEquipmentName(),
                request.severity(),
                trim(request.description()),
                trim(request.photoUrl()),
                request.photoUrls(),
                currentUserEmail(authentication),
                authentication == null ? null : authentication.getName()
        );

        damageReportRepository.save(report);
        syncRentalDamageHistory(rental, report);
        rental.setStatus(com.agroconnect.rental.entity.RentalStatus.DAMAGED);
        rental.setUpdatedAt(LocalDateTime.now());
        rentalRepository.save(rental);

        return toResponse(report);
    }

    @Override
    public DamageReportResponse getDamageReport(String id, Authentication authentication) {
        DamageReportRecord report = damageReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Damage report not found"));
        assertCanViewDamageReport(authentication, report);
        return toResponse(report);
    }

    @Override
    public DamageReportResponse resolveDamageReport(String id, Authentication authentication, ResolveDamageReportRequest request) {
        if (!currentUserIsAdmin(authentication)) {
            throw new AccessDeniedException("Only admins can resolve damage reports");
        }

        DamageReportRecord report = damageReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Damage report not found"));
        report.markResolved(trim(request == null ? null : request.resolutionNote()), currentUserEmail(authentication), authentication == null ? null : authentication.getName());
        damageReportRepository.save(report);

        Rental rental = findRentalById(report.getRentalId());
        syncRentalDamageHistory(rental, report);
        rental.setUpdatedAt(LocalDateTime.now());
        rentalRepository.save(rental);

        return toResponse(report);
    }

    private Rental findRentalById(String rentalId) {
        String trimmed = trim(rentalId);
        if (trimmed == null) {
            throw new BadRequestException("Rental id is required");
        }
        return rentalRepository.findById(trimmed)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found"));
    }

    private void syncRentalDamageHistory(Rental rental, DamageReportRecord report) {
        if (rental.getDamageReports() == null) {
            rental.setDamageReports(new ArrayList<>());
        }

        DamageReportEntry entry = rental.getDamageReports().stream()
                .filter(item -> Objects.equals(item.getId(), report.getId()))
                .findFirst()
                .orElseGet(() -> {
                    DamageReportEntry created = DamageReportEntry.create(
                            report.getRentalId(),
                            report.getSeverity(),
                            report.getDescription(),
                            report.getPhotoUrl(),
                            report.getPhotoUrls(),
                            report.getReportedById(),
                            report.getReportedByName()
                    );
                    created.setId(report.getId());
                    rental.getDamageReports().add(created);
                    return created;
                });

        entry.setRentalId(report.getRentalId());
        entry.setSeverity(report.getSeverity());
        entry.setDescription(report.getDescription());
        entry.setPhotoUrl(report.getPhotoUrl());
        entry.setPhotoUrls(report.getPhotoUrls() == null ? new ArrayList<>() : new ArrayList<>(report.getPhotoUrls()));
        entry.setStatus(report.getStatus());
        entry.setReportedAt(report.getReportedAt());
        entry.setReportedById(report.getReportedById());
        entry.setReportedByName(report.getReportedByName());
        entry.setResolvedAt(report.getResolvedAt());
        entry.setResolvedById(report.getResolvedById());
        entry.setResolvedByName(report.getResolvedByName());
        entry.setResolutionNote(report.getResolutionNote());
    }

    private void assertCanAccessRental(Authentication authentication, Rental rental) {
        if (currentUserIsAdmin(authentication)) {
            return;
        }

        String email = currentUserEmail(authentication);
        if (Objects.equals(email, normalize(rental.getOwnerId()))
                || Objects.equals(email, normalize(rental.getFarmerId()))
                || Objects.equals(email, normalize(rental.getAgentId()))) {
            return;
        }

        throw new AccessDeniedException("You can only report damage for your own rental");
    }

    private void assertCanViewDamageReport(Authentication authentication, DamageReportRecord report) {
        if (currentUserIsAdmin(authentication)) {
            return;
        }
        Rental rental = findRentalById(report.getRentalId());
        assertCanAccessRental(authentication, rental);
    }

    private boolean currentUserIsAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority));
    }

    private String currentUserEmail(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return normalize(authentication.getName());
    }

    private DamageReportResponse toResponse(DamageReportRecord report) {
        return new DamageReportResponse(
                report.getId(),
                report.getRentalId(),
                report.getRentalEquipmentId(),
                report.getRentalEquipmentName(),
                report.getSeverity(),
                report.getDescription(),
                report.getPhotoUrls(),
                report.getPhotoUrl(),
                report.getStatus(),
                report.getReportedAt(),
                report.getReportedById(),
                report.getReportedByName(),
                report.getResolvedAt(),
                report.getResolvedById(),
                report.getResolvedByName(),
                report.getResolutionNote()
        );
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    private String trim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
