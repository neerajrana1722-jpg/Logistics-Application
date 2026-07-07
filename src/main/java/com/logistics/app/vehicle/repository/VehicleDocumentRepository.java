package com.logistics.app.vehicle.repository;

import com.logistics.app.vehicle.entity.VehicleDocument;
import com.logistics.app.vehicle.entity.VehicleDocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehicleDocumentRepository extends JpaRepository<VehicleDocument, Long> {

    List<VehicleDocument> findByVehicleIdOrderByDocumentType(Long vehicleId);

    Optional<VehicleDocument> findByVehicleIdAndDocumentType(Long vehicleId, VehicleDocumentType documentType);

    @org.springframework.data.jpa.repository.Query("""
            select d from VehicleDocument d
            join fetch d.vehicle v
            where d.expiryDate <= :threshold and v.deleted = false
            order by d.expiryDate
            """)
    List<VehicleDocument> findExpiringBy(LocalDate threshold);
}
