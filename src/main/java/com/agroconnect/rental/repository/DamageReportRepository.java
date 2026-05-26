package com.agroconnect.rental.repository;

import com.agroconnect.rental.entity.DamageReportRecord;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DamageReportRepository extends MongoRepository<DamageReportRecord, String> {
    List<DamageReportRecord> findByRentalIdIgnoreCaseOrderByReportedAtDesc(String rentalId);
}
