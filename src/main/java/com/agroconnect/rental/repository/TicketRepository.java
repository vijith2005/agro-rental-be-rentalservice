package com.agroconnect.rental.repository;

import com.agroconnect.rental.entity.DisputeTicketRecord;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TicketRepository extends MongoRepository<DisputeTicketRecord, String> {
    List<DisputeTicketRecord> findByRentalIdIgnoreCaseOrderByCreatedAtDesc(String rentalId);
}
