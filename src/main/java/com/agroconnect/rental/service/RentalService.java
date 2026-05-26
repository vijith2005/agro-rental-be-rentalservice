package com.agroconnect.rental.service;

import com.agroconnect.rental.dto.ApproveRentalRequest;
import com.agroconnect.rental.dto.CreateRentalRequest;
import com.agroconnect.rental.dto.DamageReportRequest;
import com.agroconnect.rental.dto.RentalResponse;
import com.agroconnect.rental.dto.RentalStatusRequest;
import com.agroconnect.rental.dto.ScheduleRentalRequest;
import com.agroconnect.rental.dto.ReturnPickupAssignmentRequest;
import com.agroconnect.rental.dto.UsageLogRequest;
import java.util.List;
import org.springframework.security.core.Authentication;

public interface RentalService {
    RentalResponse createRental(Authentication authentication, CreateRentalRequest request);
    RentalResponse approveRental(String id, Authentication authentication, ApproveRentalRequest request);
    RentalResponse scheduleRental(String id, Authentication authentication, ScheduleRentalRequest request);
    RentalResponse assignReturnPickup(String id, Authentication authentication, ReturnPickupAssignmentRequest request);
    RentalResponse updateStatus(String id, Authentication authentication, RentalStatusRequest request);
    RentalResponse addUsageLog(String id, Authentication authentication, UsageLogRequest request);
    RentalResponse addDamageReport(String id, Authentication authentication, DamageReportRequest request);
    RentalResponse getRentalById(String id);
    List<RentalResponse> getAllRentals();
    List<RentalResponse> getRentalsForFarmer(String farmerId, Authentication authentication);
    List<RentalResponse> getRentalsForOwner(String ownerId, Authentication authentication);
    List<RentalResponse> getRentalsForAgent(String agentId, Authentication authentication);
}
