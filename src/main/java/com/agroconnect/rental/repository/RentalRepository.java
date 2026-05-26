package com.agroconnect.rental.repository;

import com.agroconnect.rental.entity.Rental;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RentalRepository extends MongoRepository<Rental, String> {
    List<Rental> findByFarmerIdIgnoreCaseOrderByUpdatedAtDesc(String farmerId);
    List<Rental> findByOwnerIdIgnoreCaseOrderByUpdatedAtDesc(String ownerId);
    List<Rental> findByAgentIdIgnoreCaseOrderByUpdatedAtDesc(String agentId);
    List<Rental> findByAgentIdIgnoreCaseOrReturnAgentIdIgnoreCaseOrderByUpdatedAtDesc(String agentId, String returnAgentId);
}
