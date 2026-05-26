package com.agroconnect.rental.service;

import com.agroconnect.rental.dto.CreateDamageReportRequest;
import com.agroconnect.rental.dto.DamageReportResponse;
import com.agroconnect.rental.dto.ResolveDamageReportRequest;
import org.springframework.security.core.Authentication;

public interface DamageReportService {
    DamageReportResponse createDamageReport(Authentication authentication, CreateDamageReportRequest request);
    DamageReportResponse getDamageReport(String id, Authentication authentication);
    DamageReportResponse resolveDamageReport(String id, Authentication authentication, ResolveDamageReportRequest request);
}
