package com.logistics.app.trip.entity;

import com.logistics.app.common.entity.BaseAuditEntity;
import com.logistics.app.customer.entity.Customer;
import com.logistics.app.driver.entity.Driver;
import com.logistics.app.vehicle.entity.Vehicle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "trips")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false, of = "id")
public class Trip extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lr_number", nullable = false, length = 30)
    private String lrNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @Column(nullable = false, length = 200)
    private String source;

    @Column(nullable = false, length = 200)
    private String destination;

    @Column(name = "route_via", length = 500)
    private String routeVia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignor_id", nullable = false)
    private Customer consignor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_id", nullable = false)
    private Customer consignee;

    @Column(name = "material_description", length = 300)
    private String materialDescription;

    @Column(name = "weight_tons", precision = 10, scale = 2)
    private BigDecimal weightTons;

    @Column(name = "freight_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal freightAmount;

    @Column(name = "advance_paid", nullable = false, precision = 12, scale = 2)
    private BigDecimal advancePaid = BigDecimal.ZERO;

    @Column(name = "driver_cost_allocation", nullable = false, precision = 12, scale = 2)
    private BigDecimal driverCostAllocation = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TripStatus status = TripStatus.PLANNED;

    @Column(name = "pod_file_path", length = 500)
    private String podFilePath;

    @Column(name = "trip_date", nullable = false)
    private LocalDate tripDate = LocalDate.now();

    @Column(name = "distance_km", precision = 8, scale = 2)
    private BigDecimal distanceKm;
}
