package com.logistics.app.salary.repository;

import com.logistics.app.salary.entity.DriverSalarySettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DriverSalarySettlementRepository extends JpaRepository<DriverSalarySettlement, Long> {

    @Query("""
            select s from DriverSalarySettlement s join fetch s.driver
            where s.deleted = false order by s.periodYear desc, s.periodMonth desc
            """)
    List<DriverSalarySettlement> findAllActive();

    @Query("select s from DriverSalarySettlement s join fetch s.driver where s.id = :id and s.deleted = false")
    Optional<DriverSalarySettlement> findByIdActive(Long id);

    boolean existsByDriverIdAndPeriodYearAndPeriodMonthAndDeletedFalse(Long driverId, int periodYear, int periodMonth);

    @Query("""
            select s from DriverSalarySettlement s join fetch s.driver
            where s.driver.id = :driverId and s.deleted = false order by s.periodYear desc, s.periodMonth desc
            """)
    List<DriverSalarySettlement> findByDriverId(Long driverId);
}
