package com.logistics.app.salary.repository;

import com.logistics.app.salary.entity.DriverSalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DriverSalaryStructureRepository extends JpaRepository<DriverSalaryStructure, Long> {

    Optional<DriverSalaryStructure> findByDriverId(Long driverId);
}
