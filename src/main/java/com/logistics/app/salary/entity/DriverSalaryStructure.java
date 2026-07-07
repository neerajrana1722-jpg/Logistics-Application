package com.logistics.app.salary.entity;

import com.logistics.app.common.entity.SimpleAuditEntity;
import com.logistics.app.driver.entity.Driver;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "driver_salary_structures")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false, of = "id")
public class DriverSalaryStructure extends SimpleAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false, unique = true)
    private Driver driver;

    @Enumerated(EnumType.STRING)
    @Column(name = "salary_type", nullable = false, length = 20)
    private SalaryType salaryType;

    @Column(name = "fixed_monthly_amount", precision = 12, scale = 2)
    private BigDecimal fixedMonthlyAmount;

    @Column(name = "per_trip_rate", precision = 12, scale = 2)
    private BigDecimal perTripRate;

    @Column(name = "per_km_rate", precision = 12, scale = 2)
    private BigDecimal perKmRate;
}
