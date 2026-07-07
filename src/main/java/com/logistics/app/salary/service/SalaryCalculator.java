package com.logistics.app.salary.service;

import com.logistics.app.salary.entity.DriverSalaryStructure;
import com.logistics.app.salary.entity.SalaryType;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pure calculation logic, kept free of repository/transaction concerns so it can be
 * unit-tested directly (salary calc is one of the three calculations - P&L, GST, salary -
 * the spec explicitly calls out as needing test coverage).
 */
public final class SalaryCalculator {

    private SalaryCalculator() {
    }

    public static BigDecimal calculateBase(DriverSalaryStructure structure, long closedTripCount, BigDecimal totalDistanceKm) {
        if (structure.getSalaryType() == SalaryType.FIXED_MONTHLY) {
            return nullToZero(structure.getFixedMonthlyAmount());
        }
        if (structure.getSalaryType() == SalaryType.PER_TRIP) {
            return nullToZero(structure.getPerTripRate())
                    .multiply(BigDecimal.valueOf(closedTripCount))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        if (structure.getSalaryType() == SalaryType.PER_KM) {
            return nullToZero(structure.getPerKmRate())
                    .multiply(nullToZero(totalDistanceKm))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        throw new IllegalArgumentException("Unknown salary type: " + structure.getSalaryType());
    }

    public static BigDecimal calculateNetPayable(BigDecimal base, BigDecimal bhatta, BigDecimal advancesDeducted,
                                                  BigDecimal otherDeductions) {
        return nullToZero(base)
                .add(nullToZero(bhatta))
                .subtract(nullToZero(advancesDeducted))
                .subtract(nullToZero(otherDeductions))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
