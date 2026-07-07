package com.logistics.app.vehicle.repository;

import com.logistics.app.vehicle.entity.VehicleMaintenanceLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleMaintenanceLogRepository extends JpaRepository<VehicleMaintenanceLog, Long> {

    List<VehicleMaintenanceLog> findByVehicleIdOrderByServiceDateDesc(Long vehicleId);
}
