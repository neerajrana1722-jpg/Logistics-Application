package com.logistics.app.trip.repository;

import com.logistics.app.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {

    @Query("""
            select t from Trip t
            join fetch t.vehicle join fetch t.driver join fetch t.consignor join fetch t.consignee
            where t.deleted = false order by t.id desc
            """)
    List<Trip> findAllActive();

    @Query("""
            select t from Trip t
            join fetch t.vehicle join fetch t.driver join fetch t.consignor join fetch t.consignee
            where t.id = :id and t.deleted = false
            """)
    Optional<Trip> findByIdActive(Long id);

    @Query("""
            select t from Trip t
            join fetch t.vehicle join fetch t.driver join fetch t.consignor join fetch t.consignee
            where t.tripDate = :date and t.deleted = false order by t.id
            """)
    List<Trip> findByTripDate(LocalDate date);

    boolean existsByVehicleIdAndStatusNotAndDeletedFalse(Long vehicleId, com.logistics.app.trip.entity.TripStatus status);

    boolean existsByDriverIdAndStatusNotAndDeletedFalse(Long driverId, com.logistics.app.trip.entity.TripStatus status);

    @Query("""
            select t from Trip t
            join fetch t.vehicle join fetch t.driver join fetch t.consignor join fetch t.consignee
            where t.consignor.id = :customerId and t.status = 'CLOSED' and t.deleted = false
            and t.id not in (select li.trip.id from InvoiceLineItem li)
            order by t.tripDate
            """)
    List<Trip> findBillableTripsForCustomer(Long customerId);

    @Query("""
            select count(t) from Trip t
            where t.driver.id = :driverId and t.status = 'CLOSED' and t.deleted = false
            and t.tripDate between :start and :end
            """)
    long countClosedTripsForDriverInPeriod(Long driverId, LocalDate start, LocalDate end);

    @Query("""
            select coalesce(sum(t.distanceKm), 0) from Trip t
            where t.driver.id = :driverId and t.status = 'CLOSED' and t.deleted = false
            and t.tripDate between :start and :end
            """)
    java.math.BigDecimal sumDistanceForDriverInPeriod(Long driverId, LocalDate start, LocalDate end);

    @Query("""
            select t from Trip t
            join fetch t.vehicle join fetch t.driver join fetch t.consignor join fetch t.consignee
            where t.status = 'CLOSED' and t.deleted = false and t.tripDate between :start and :end
            order by t.tripDate
            """)
    List<Trip> findClosedTripsBetween(LocalDate start, LocalDate end);
}
