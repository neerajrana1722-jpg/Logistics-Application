package com.logistics.app.vehicle.repository;

import com.logistics.app.vehicle.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByDeletedFalseOrderByRegistrationNumber();

    Optional<Vehicle> findByIdAndDeletedFalse(Long id);

    boolean existsByRegistrationNumberAndDeletedFalse(String registrationNumber);

    boolean existsByRegistrationNumberAndDeletedFalseAndIdNot(String registrationNumber, Long id);
}
