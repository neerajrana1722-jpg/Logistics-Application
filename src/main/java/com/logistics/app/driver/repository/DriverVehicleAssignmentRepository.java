package com.logistics.app.driver.repository;

import com.logistics.app.driver.entity.DriverVehicleAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DriverVehicleAssignmentRepository extends JpaRepository<DriverVehicleAssignment, Long> {

    @Query("""
            select a from DriverVehicleAssignment a
            join fetch a.vehicle
            where a.driver.id = :driverId
            order by a.assignedAt desc
            """)
    List<DriverVehicleAssignment> findByDriverIdOrderByAssignedAtDesc(Long driverId);

    Optional<DriverVehicleAssignment> findByDriverIdAndUnassignedAtIsNull(Long driverId);

    Optional<DriverVehicleAssignment> findByVehicleIdAndUnassignedAtIsNull(Long vehicleId);
}
