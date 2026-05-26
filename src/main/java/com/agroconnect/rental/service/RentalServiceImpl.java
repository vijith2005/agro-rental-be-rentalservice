package com.agroconnect.rental.service;

import com.agroconnect.rental.dto.ApproveRentalRequest;
import com.agroconnect.rental.dto.CreateDamageReportRequest;
import com.agroconnect.rental.dto.CreateRentalRequest;
import com.agroconnect.rental.dto.DamageReportRequest;
import com.agroconnect.rental.dto.RentalResponse;
import com.agroconnect.rental.dto.RentalStatusRequest;
import com.agroconnect.rental.dto.ScheduleRentalRequest;
import com.agroconnect.rental.dto.ReturnPickupAssignmentRequest;
import com.agroconnect.rental.dto.UsageLogRequest;
import com.agroconnect.rental.entity.DamageReportEntry;
import com.agroconnect.rental.entity.Rental;
import com.agroconnect.rental.entity.RentalSchedule;
import com.agroconnect.rental.entity.RentalStatus;
import com.agroconnect.rental.entity.UsageLogEntry;
import com.agroconnect.rental.exception.BadRequestException;
import com.agroconnect.rental.exception.ResourceNotFoundException;
import com.agroconnect.rental.repository.RentalRepository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.model.Filters;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class RentalServiceImpl implements RentalService {

    private static final Logger log = LoggerFactory.getLogger(RentalServiceImpl.class);
    private static final String FARMER_PROFILE_DATABASE = "AgroRental";
    private static final String FARMER_PROFILE_COLLECTION = "user_management";

    private final RentalRepository rentalRepository;
    private final DamageReportService damageReportService;
    private final MongoClient mongoClient;

    public RentalServiceImpl(
            RentalRepository rentalRepository,
            DamageReportService damageReportService,
            MongoClient mongoClient
    ) {
        this.rentalRepository = rentalRepository;
        this.damageReportService = damageReportService;
        this.mongoClient = mongoClient;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void backfillLegacyDeliveryLocations() {
        int updatedCount = 0;
        for (Rental rental : rentalRepository.findAll()) {
            try {
                if (backfillDeliveryLocation(rental)) {
                    rentalRepository.save(rental);
                    updatedCount++;
                }
            } catch (RuntimeException ex) {
                log.warn("Skipping delivery location backfill for rental {}.", rental.getId(), ex);
            }
        }
        if (updatedCount > 0) {
            log.info("Backfilled {} rental delivery locations from farmer profiles.", updatedCount);
        }
    }

    @Override
    public RentalResponse createRental(Authentication authentication, CreateRentalRequest request) {
        String farmerId = currentUserEmail(authentication);
        validateDateRange(request.startDate(), request.endDate());

        Rental rental = new Rental();
        rental.setId("rental-" + UUID.randomUUID());
        rental.setEquipmentId(trim(request.equipmentId()));
        rental.setEquipmentName(trim(request.equipmentName()));
        rental.setOwnerId(normalize(request.ownerId()));
        rental.setOwnerName(defaultIfBlank(request.ownerName(), request.ownerId()));
        rental.setFarmerId(farmerId);
        rental.setFarmerName(defaultIfBlank(request.farmerName(), farmerId));
        rental.setPickupLocation(trimToNull(request.pickupLocation()));
        rental.setDeliveryLocation(trimToNull(request.deliveryLocation()));
        backfillDeliveryLocation(rental);
        rental.setStartDate(request.startDate());
        rental.setEndDate(request.endDate());
        rental.setDailyRate(request.dailyRate());
        rental.setTotalAmount(resolveTotalAmount(request));
        rental.setPaymentMethod(trimToNull(request.paymentMethod()));
        rental.setNotes(trimToNull(request.notes()));
        rental.setStatus(RentalStatus.REQUESTED);
        rental.setUsageLogs(new ArrayList<>());
        rental.setDamageReports(new ArrayList<>());
        rental.setRequestedAt(LocalDateTime.now());
        rental.setCreatedAt(LocalDateTime.now());
        rental.setUpdatedAt(LocalDateTime.now());

        Rental saved = rentalRepository.save(rental);
        return toResponse(saved);
    }

    @Override
    public RentalResponse approveRental(String id, Authentication authentication, ApproveRentalRequest request) {
        Rental rental = findByIdOrThrow(id);
        assertOwnerOrAdmin(authentication, rental);

        rental.setStatus(RentalStatus.APPROVED);
        rental.setApprovalNote(trimToNull(request == null ? null : request.approvalNote()));
        rental.setApprovedAt(LocalDateTime.now());
        rental.setUpdatedAt(LocalDateTime.now());

        return toResponse(rentalRepository.save(rental));
    }

    @Override
    public RentalResponse scheduleRental(String id, Authentication authentication, ScheduleRentalRequest request) {
        Rental rental = findByIdOrThrow(id);
        assertOwnerAgentOrAdmin(authentication, rental);

        if (request == null) {
            throw new BadRequestException("Schedule details are required");
        }

        RentalSchedule schedule = new RentalSchedule();
        schedule.setPickupDateTime(request.pickupDateTime());
        schedule.setDeliveryDateTime(request.deliveryDateTime());
        schedule.setReturnDateTime(request.returnDateTime());
        schedule.setAgentId(trimToNull(request.agentId()) == null ? rental.getAgentId() : normalize(request.agentId()));
        schedule.setAgentName(defaultIfBlank(request.agentName(), request.agentId()));
        schedule.setDeliveryLocation(defaultIfBlank(request.deliveryLocation(), rental.getDeliveryLocation()));
        schedule.setRouteNote(trimToNull(request.routeNote()));

        rental.setSchedule(schedule);
        if (schedule.getAgentId() != null) {
            rental.setAgentId(schedule.getAgentId());
            rental.setAgentName(defaultIfBlank(schedule.getAgentName(), schedule.getAgentId()));
        }
        if (schedule.getDeliveryLocation() != null) {
            rental.setDeliveryLocation(schedule.getDeliveryLocation());
        }
        if (rental.getStatus() == RentalStatus.REQUESTED || rental.getStatus() == RentalStatus.APPROVED) {
            rental.setStatus(RentalStatus.SCHEDULED);
        }
        rental.setUpdatedAt(LocalDateTime.now());

        return toResponse(rentalRepository.save(rental));
    }

    @Override
    public RentalResponse assignReturnPickup(String id, Authentication authentication, ReturnPickupAssignmentRequest request) {
        Rental rental = findByIdOrThrow(id);
        assertAdmin(authentication);

        if (request == null) {
            throw new BadRequestException("Return pickup details are required");
        }

        String agentId = normalize(request.agentId());
        if (agentId == null) {
            throw new BadRequestException("Return pickup agent is required");
        }

        String agentName = defaultIfBlank(request.agentName(), request.agentId());
        rental.setReturnAgentId(agentId);
        rental.setReturnAgentName(agentName);

        RentalSchedule schedule = rental.getSchedule();
        if (schedule == null) {
            schedule = new RentalSchedule();
        }
        if (request.returnDateTime() != null) {
            schedule.setReturnDateTime(request.returnDateTime());
        }
        schedule.setRouteNote(appendNote(schedule.getRouteNote(), trimToNull(request.routeNote())));
        rental.setSchedule(schedule);
        rental.setUpdatedAt(LocalDateTime.now());

        return toResponse(rentalRepository.save(rental));
    }

    @Override
    public RentalResponse updateStatus(String id, Authentication authentication, RentalStatusRequest request) {
        Rental rental = findByIdOrThrow(id);
        RentalStatus nextStatus = request == null ? null : request.status();
        if (nextStatus == null) {
            throw new BadRequestException("Status is required");
        }

        assertCanUpdateStatus(authentication, rental, nextStatus);

        rental.setStatus(nextStatus);
        if (nextStatus == RentalStatus.PAID) {
            rental.setPaidAt(LocalDateTime.now());
        }
        rental.setNotes(appendNote(rental.getNotes(), trimToNull(request.note())));
        rental.setUpdatedAt(LocalDateTime.now());

        return toResponse(rentalRepository.save(rental));
    }

    @Override
    public RentalResponse addUsageLog(String id, Authentication authentication, UsageLogRequest request) {
        Rental rental = findByIdOrThrow(id);
        assertCanLogActivity(authentication, rental);

        UsageLogEntry entry = UsageLogEntry.create(
                trimToNull(request == null ? null : request.details()),
                request == null ? null : request.machineHours(),
                request == null ? null : request.fuelLevel(),
                request == null ? null : request.acresCovered(),
                currentUserEmail(authentication),
                authentication == null ? null : authentication.getName()
        );

        rental.getUsageLogs().add(entry);
        rental.setUpdatedAt(LocalDateTime.now());
        return toResponse(rentalRepository.save(rental));
    }

    @Override
    public RentalResponse addDamageReport(String id, Authentication authentication, DamageReportRequest request) {
        Rental rental = findByIdOrThrow(id);
        assertCanLogActivity(authentication, rental);

        damageReportService.createDamageReport(authentication, new CreateDamageReportRequest(
                id,
                request.severity(),
                request.description(),
                request.photoUrl(),
                request.photoUrls()
        ));

        return toResponse(findByIdOrThrow(id));
    }

    @Override
    public RentalResponse getRentalById(String id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Override
    public List<RentalResponse> getAllRentals() {
        return rentalRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(Rental::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                                .thenComparing(Rental::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                                .thenComparing(Rental::getId, Comparator.nullsLast(Comparator.reverseOrder()))
                )
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<RentalResponse> getRentalsForFarmer(String farmerId, Authentication authentication) {
        assertRequestedIdentity(authentication, farmerId, "farmer");
        return rentalRepository.findByFarmerIdIgnoreCaseOrderByUpdatedAtDesc(normalize(farmerId))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<RentalResponse> getRentalsForOwner(String ownerId, Authentication authentication) {
        assertRequestedIdentity(authentication, ownerId, "owner");
        return rentalRepository.findByOwnerIdIgnoreCaseOrderByUpdatedAtDesc(normalize(ownerId))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<RentalResponse> getRentalsForAgent(String agentId, Authentication authentication) {
        assertRequestedIdentity(authentication, agentId, "agent");
        String normalizedAgent = normalize(agentId);
        return rentalRepository.findByAgentIdIgnoreCaseOrReturnAgentIdIgnoreCaseOrderByUpdatedAtDesc(normalizedAgent, normalizedAgent)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Rental findByIdOrThrow(String id) {
        if (id == null || id.isBlank()) {
            throw new BadRequestException("Rental id is required");
        }
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found"));
        if (rental.getUsageLogs() == null) {
            rental.setUsageLogs(new java.util.ArrayList<>());
        }
        if (rental.getDamageReports() == null) {
            rental.setDamageReports(new java.util.ArrayList<>());
        }
        return rental;
    }

    private void assertOwnerOrAdmin(Authentication authentication, Rental rental) {
        if (currentUserIsAdmin(authentication)) {
            return;
        }
        if (!Objects.equals(currentUserEmail(authentication), rental.getOwnerId())) {
            throw new AccessDeniedException("You can only manage your own rentals");
        }
    }

    private void assertOwnerAgentOrAdmin(Authentication authentication, Rental rental) {
        if (currentUserIsAdmin(authentication)) {
            return;
        }

        String email = currentUserEmail(authentication);
        String role = currentUserRole(authentication);
        if (!Objects.equals(email, rental.getOwnerId()) && !Objects.equals(email, rental.getAgentId())
                && !"OWNER".equals(role) && !"AGENT".equals(role)) {
            throw new AccessDeniedException("You can only manage this rental");
        }
    }

    private void assertCanUpdateStatus(Authentication authentication, Rental rental, RentalStatus nextStatus) {
        if (currentUserIsAdmin(authentication)) {
            return;
        }

        String email = currentUserEmail(authentication);
        String role = currentUserRole(authentication);
        if (Objects.equals(email, rental.getOwnerId()) && "OWNER".equals(role)) {
            return;
        }
        if (Objects.equals(email, rental.getAgentId()) && "AGENT".equals(role)) {
            return;
        }
        if (Objects.equals(email, rental.getFarmerId()) && "FARMER".equals(role) && nextStatus == RentalStatus.CANCELLED) {
            return;
        }
        throw new AccessDeniedException("You can only update this rental");
    }

    private void assertCanLogActivity(Authentication authentication, Rental rental) {
        if (currentUserIsAdmin(authentication)) {
            return;
        }

        String email = currentUserEmail(authentication);
        String role = currentUserRole(authentication);
        if (Objects.equals(email, rental.getOwnerId()) && "OWNER".equals(role)) {
            return;
        }
        if (Objects.equals(email, rental.getAgentId()) && "AGENT".equals(role)) {
            return;
        }
        if (Objects.equals(email, rental.getFarmerId()) && "FARMER".equals(role)) {
            return;
        }
        throw new AccessDeniedException("You can only log activity for your own rental");
    }

    private void assertRequestedIdentity(Authentication authentication, String pathIdentity, String label) {
        if (currentUserIsAdmin(authentication)) {
            return;
        }

        String email = currentUserEmail(authentication);
        if (!Objects.equals(email, normalize(pathIdentity))) {
            throw new AccessDeniedException("You can only view your own " + label + " rentals");
        }
    }

    private void assertAdmin(Authentication authentication) {
        if (!currentUserIsAdmin(authentication)) {
            throw new AccessDeniedException("Admin privileges are required");
        }
    }

    private boolean currentUserIsAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority));
    }

    private String currentUserRole(Authentication authentication) {
        if (authentication == null) {
            return "";
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority != null && authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .findFirst()
                .orElse("");
    }

    private String currentUserEmail(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return normalize(authentication.getName());
    }

    private RentalResponse toResponse(Rental rental) {
        String deliveryLocation = resolveDisplayDeliveryLocation(rental);
        RentalSchedule schedule = cloneScheduleWithDeliveryLocation(rental.getSchedule(), deliveryLocation);
        List<UsageLogEntry> usageLogs = rental.getUsageLogs() == null ? List.of() : List.copyOf(rental.getUsageLogs());
        List<DamageReportEntry> damageReports = rental.getDamageReports() == null ? List.of() : List.copyOf(rental.getDamageReports());
        return new RentalResponse(
                rental.getId(),
                rental.getEquipmentId(),
                rental.getEquipmentName(),
                rental.getOwnerId(),
                rental.getOwnerName(),
                rental.getFarmerId(),
                rental.getFarmerName(),
                rental.getAgentId(),
                rental.getAgentName(),
                rental.getReturnAgentId(),
                rental.getReturnAgentName(),
                rental.getPickupLocation(),
                deliveryLocation,
                rental.getStartDate(),
                rental.getEndDate(),
                durationDays(rental.getStartDate(), rental.getEndDate()),
                rental.getDailyRate(),
                rental.getTotalAmount(),
                rental.getPaymentMethod(),
                rental.getNotes(),
                rental.getApprovalNote(),
                rental.getStatus(),
                schedule,
                usageLogs,
                damageReports,
                rental.getRequestedAt(),
                rental.getApprovedAt(),
                rental.getPaidAt(),
                rental.getCreatedAt(),
                rental.getUpdatedAt()
        );
    }

    private RentalSchedule cloneScheduleWithDeliveryLocation(RentalSchedule schedule, String deliveryLocation) {
        if (schedule == null) {
            return null;
        }
        return new RentalSchedule(
                schedule.getPickupDateTime(),
                schedule.getDeliveryDateTime(),
                schedule.getReturnDateTime(),
                schedule.getAgentId(),
                schedule.getAgentName(),
                deliveryLocation == null ? schedule.getDeliveryLocation() : deliveryLocation,
                schedule.getRouteNote()
        );
    }

    private String resolveDisplayDeliveryLocation(Rental rental) {
        String pickupLocation = trimToNull(rental.getPickupLocation());
        String deliveryLocation = trimToNull(rental.getDeliveryLocation());
        if (deliveryLocation != null && !sameLocation(pickupLocation, deliveryLocation)) {
            return deliveryLocation;
        }

        RentalSchedule schedule = rental.getSchedule();
        if (schedule != null) {
            String scheduleDeliveryLocation = trimToNull(schedule.getDeliveryLocation());
            if (scheduleDeliveryLocation != null && !sameLocation(pickupLocation, scheduleDeliveryLocation)) {
                return scheduleDeliveryLocation;
            }
        }

        String farmerAddress = resolveFarmerAddress(rental.getFarmerId());
        if (farmerAddress != null && !sameLocation(pickupLocation, farmerAddress)) {
            return farmerAddress;
        }

        return deliveryLocation;
    }

    private boolean backfillDeliveryLocation(Rental rental) {
        String pickupLocation = trimToNull(rental.getPickupLocation());
        String currentDeliveryLocation = trimToNull(rental.getDeliveryLocation());
        String resolvedDeliveryLocation = resolveFarmerAddress(rental.getFarmerId());
        if (resolvedDeliveryLocation == null || sameLocation(pickupLocation, resolvedDeliveryLocation)) {
            return false;
        }

        boolean changed = false;
        if (!sameLocation(currentDeliveryLocation, resolvedDeliveryLocation)) {
            rental.setDeliveryLocation(resolvedDeliveryLocation);
            changed = true;
        }

        RentalSchedule schedule = rental.getSchedule();
        if (schedule != null && !sameLocation(trimToNull(schedule.getDeliveryLocation()), resolvedDeliveryLocation)) {
            schedule.setDeliveryLocation(resolvedDeliveryLocation);
            changed = true;
        }

        if (changed) {
            rental.setUpdatedAt(LocalDateTime.now());
        }
        return changed;
    }

    private String resolveFarmerAddress(String farmerId) {
        String normalizedFarmerId = normalize(farmerId);
        if (normalizedFarmerId == null) {
            return null;
        }

        try {
            Document profile = mongoClient
                    .getDatabase(FARMER_PROFILE_DATABASE)
                    .getCollection(FARMER_PROFILE_COLLECTION)
                    .find(Filters.eq("email", normalizedFarmerId))
                    .first();

            if (profile == null) {
                return null;
            }

            return joinAddressParts(
                    profile.getString("address"),
                    profile.getString("district"),
                    profile.getString("state")
            );
        } catch (RuntimeException ex) {
            log.warn("Unable to resolve farmer address for {}. Continuing without profile backfill.", normalizedFarmerId, ex);
            return null;
        }
    }

    private String joinAddressParts(String... parts) {
        return Arrays.stream(parts)
                .map(this::trimToNull)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private boolean sameLocation(String left, String right) {
        return normalizeLocation(left).equals(normalizeLocation(right));
    }

    private String normalizeLocation(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private Integer durationDays(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return (int) Math.max(days, 1);
    }

    private Integer resolveTotalAmount(CreateRentalRequest request) {
        if (request.totalAmount() != null && request.totalAmount() > 0) {
            return request.totalAmount();
        }
        return request.dailyRate() * durationDays(request.startDate(), request.endDate());
    }

    private void validateDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new BadRequestException("Start date and end date are required");
        }
        java.time.LocalDate today = java.time.LocalDate.now();
        if (startDate.isBefore(today) || endDate.isBefore(today)) {
            throw new BadRequestException("Booking dates must be today or in the future");
        }
        if (endDate.isBefore(startDate)) {
            throw new BadRequestException("End date cannot be before start date");
        }
    }

    private String appendNote(String existing, String next) {
        if (next == null || next.isBlank()) {
            return existing;
        }
        if (existing == null || existing.isBlank()) {
            return next;
        }
        return existing + " | " + next;
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String defaultIfBlank(String value, String fallback) {
        String trimmed = trimToNull(value);
        if (trimmed != null) {
            return trimmed;
        }
        return fallback == null ? null : fallback.trim();
    }
}
