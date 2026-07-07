package com.logistics.app.salary.repository;

import com.logistics.app.salary.entity.DriverAdvance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface DriverAdvanceRepository extends JpaRepository<DriverAdvance, Long> {

    List<DriverAdvance> findByDriverIdAndDeletedFalseOrderByAdvanceDateDesc(Long driverId);

    @Query("""
            select a from DriverAdvance a
            where a.driver.id = :driverId and a.settled = false and a.deleted = false
            and a.advanceDate <= :throughDate
            order by a.advanceDate
            """)
    List<DriverAdvance> findUnsettledUpTo(Long driverId, LocalDate throughDate);
}
