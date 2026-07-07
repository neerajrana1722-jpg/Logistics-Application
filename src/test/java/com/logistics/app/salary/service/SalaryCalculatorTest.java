package com.logistics.app.salary.service;

import com.logistics.app.salary.entity.DriverSalaryStructure;
import com.logistics.app.salary.entity.SalaryType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class SalaryCalculatorTest {

    private DriverSalaryStructure structureOf(SalaryType type, String fixed, String perTrip, String perKm) {
        DriverSalaryStructure structure = new DriverSalaryStructure();
        structure.setSalaryType(type);
        structure.setFixedMonthlyAmount(fixed == null ? null : new BigDecimal(fixed));
        structure.setPerTripRate(perTrip == null ? null : new BigDecimal(perTrip));
        structure.setPerKmRate(perKm == null ? null : new BigDecimal(perKm));
        return structure;
    }

    @Test
    void fixedMonthly_ignoresTripsAndDistance() {
        DriverSalaryStructure structure = structureOf(SalaryType.FIXED_MONTHLY, "25000.00", null, null);

        BigDecimal base = SalaryCalculator.calculateBase(structure, 12, new BigDecimal("5000.00"));

        assertThat(base).isEqualByComparingTo("25000.00");
    }

    @Test
    void perTrip_multipliesRateByClosedTripCount() {
        DriverSalaryStructure structure = structureOf(SalaryType.PER_TRIP, null, "500.00", null);

        BigDecimal base = SalaryCalculator.calculateBase(structure, 8, null);

        assertThat(base).isEqualByComparingTo("4000.00");
    }

    @Test
    void perKm_multipliesRateByTotalDistance() {
        DriverSalaryStructure structure = structureOf(SalaryType.PER_KM, null, null, "3.50");

        BigDecimal base = SalaryCalculator.calculateBase(structure, 0, new BigDecimal("1200.00"));

        assertThat(base).isEqualByComparingTo("4200.00");
    }

    @Test
    void perKm_withNullDistance_treatsAsZero() {
        DriverSalaryStructure structure = structureOf(SalaryType.PER_KM, null, null, "3.50");

        BigDecimal base = SalaryCalculator.calculateBase(structure, 0, null);

        assertThat(base).isEqualByComparingTo("0.00");
    }

    @Test
    void netPayable_subtractsAdvancesAndDeductionsFromBasePlusBhatta() {
        BigDecimal net = SalaryCalculator.calculateNetPayable(
                new BigDecimal("25000.00"), new BigDecimal("3000.00"),
                new BigDecimal("5000.00"), new BigDecimal("500.00"));

        assertThat(net).isEqualByComparingTo("22500.00");
    }

    @Test
    void netPayable_treatsNullComponentsAsZero() {
        BigDecimal net = SalaryCalculator.calculateNetPayable(new BigDecimal("10000.00"), null, null, null);

        assertThat(net).isEqualByComparingTo("10000.00");
    }

    @Test
    void netPayable_canGoNegativeWhenAdvancesExceedEarnings() {
        BigDecimal net = SalaryCalculator.calculateNetPayable(
                new BigDecimal("1000.00"), BigDecimal.ZERO, new BigDecimal("5000.00"), BigDecimal.ZERO);

        assertThat(net).isEqualByComparingTo("-4000.00");
    }
}
