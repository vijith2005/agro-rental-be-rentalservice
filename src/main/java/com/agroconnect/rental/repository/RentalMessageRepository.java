package com.agroconnect.rental.repository;

import com.agroconnect.rental.entity.RentalMessageEntry;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RentalMessageRepository extends MongoRepository<RentalMessageEntry, String> {
    List<RentalMessageEntry> findByRentalIdIgnoreCaseOrderByCreatedAtAsc(String rentalId);
}
