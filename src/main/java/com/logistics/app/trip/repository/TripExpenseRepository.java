package com.logistics.app.trip.repository;

import com.logistics.app.trip.entity.TripExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TripExpenseRepository extends JpaRepository<TripExpense, Long> {

    List<TripExpense> findByTripIdOrderByExpenseDateDesc(Long tripId);

    @Query("select coalesce(sum(e.amount), 0) from TripExpense e where e.trip.id = :tripId")
    BigDecimal sumAmountByTripId(Long tripId);

    @Query("""
            select coalesce(sum(e.amount), 0) from TripExpense e
            where e.trip.driver.id = :driverId and e.expenseType = 'DRIVER_BHATTA'
            and e.expenseDate between :start and :end
            """)
    BigDecimal sumBhattaForDriverInPeriod(Long driverId, LocalDate start, LocalDate end);

    @Query("""
            select e from TripExpense e join fetch e.trip t join fetch t.vehicle
            where e.expenseType = 'DIESEL' and e.expenseDate between :start and :end
            """)
    List<TripExpense> findDieselExpensesBetween(LocalDate start, LocalDate end);
}
