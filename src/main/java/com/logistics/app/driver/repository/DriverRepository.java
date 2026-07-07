package com.logistics.app.driver.repository;

import com.logistics.app.driver.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    List<Driver> findByDeletedFalseOrderByName();

    Optional<Driver> findByIdAndDeletedFalse(Long id);

    boolean existsByLicenseNumberAndDeletedFalse(String licenseNumber);

    boolean existsByLicenseNumberAndDeletedFalseAndIdNot(String licenseNumber, Long id);
}
