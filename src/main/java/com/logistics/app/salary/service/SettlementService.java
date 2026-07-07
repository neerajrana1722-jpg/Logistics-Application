package com.logistics.app.salary.service;

import com.logistics.app.driver.entity.Driver;
import com.logistics.app.driver.repository.DriverRepository;
import com.logistics.app.salary.dto.MarkPaidForm;
import com.logistics.app.salary.dto.SettlementGenerateForm;
import com.logistics.app.salary.entity.DriverAdvance;
import com.logistics.app.salary.entity.DriverSalarySettlement;
import com.logistics.app.salary.entity.DriverSalaryStructure;
import com.logistics.app.salary.entity.SettlementStatus;
import com.logistics.app.salary.repository.DriverAdvanceRepository;
import com.logistics.app.salary.repository.DriverSalarySettlementRepository;
import com.logistics.app.salary.repository.DriverSalaryStructureRepository;
import com.logistics.app.trip.repository.TripExpenseRepository;
import com.logistics.app.trip.repository.TripRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SettlementService {

    private final DriverSalarySettlementRepository settlementRepository;
    private final DriverSalaryStructureRepository structureRepository;
    private final DriverAdvanceRepository advanceRepository;
    private final TripRepository tripRepository;
    private final TripExpenseRepository tripExpenseRepository;
    private final DriverRepository driverRepository;

    @Transactional(readOnly = true)
    public List<DriverSalarySettlement> findAll() {
        return settlementRepository.findAllActive();
    }

    @Transactional(readOnly = true)
    public DriverSalarySettlement getOrThrow(Long id) {
        return settlementRepository.findByIdActive(id)
                .orElseThrow(() -> new EntityNotFoundException("Settlement not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<DriverSalarySettlement> findByDriver(Long driverId) {
        return settlementRepository.findByDriverId(driverId);
    }

    /**
     * Generates one settlement per driver per month. Any unsettled advance up to the end
     * of the period is pulled in and deducted here (business rule: "advance to driver must
     * auto-reflect in that month's salary settlement"), then linked and marked settled so
     * it can never be double-counted in a later settlement.
     */
    public DriverSalarySettlement generate(SettlementGenerateForm form) {
        if (settlementRepository.existsByDriverIdAndPeriodYearAndPeriodMonthAndDeletedFalse(
                form.getDriverId(), form.getPeriodYear(), form.getPeriodMonth())) {
            throw new IllegalStateException("A settlement already exists for this driver and period");
        }

        Driver driver = driverRepository.findByIdAndDeletedFalse(form.getDriverId())
                .orElseThrow(() -> new EntityNotFoundException("Driver not found: " + form.getDriverId()));

        DriverSalaryStructure structure = structureRepository.findByDriverId(form.getDriverId())
                .orElseThrow(() -> new IllegalStateException("No salary structure configured for this driver yet"));

        YearMonth period = YearMonth.of(form.getPeriodYear(), form.getPeriodMonth());
        LocalDate periodStart = period.atDay(1);
        LocalDate periodEnd = period.atEndOfMonth();

        long tripCount = tripRepository.countClosedTripsForDriverInPeriod(form.getDriverId(), periodStart, periodEnd);
        BigDecimal totalKm = tripRepository.sumDistanceForDriverInPeriod(form.getDriverId(), periodStart, periodEnd);
        BigDecimal baseAmount = SalaryCalculator.calculateBase(structure, tripCount, totalKm);

        BigDecimal bhattaAmount = tripExpenseRepository.sumBhattaForDriverInPeriod(form.getDriverId(), periodStart, periodEnd);

        List<DriverAdvance> unsettledAdvances = advanceRepository.findUnsettledUpTo(form.getDriverId(), periodEnd);
        BigDecimal advancesDeducted = unsettledAdvances.stream()
                .map(DriverAdvance::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal otherDeductions = form.getOtherDeductions() == null ? BigDecimal.ZERO : form.getOtherDeductions();
        BigDecimal netPayable = SalaryCalculator.calculateNetPayable(baseAmount, bhattaAmount, advancesDeducted, otherDeductions);

        DriverSalarySettlement settlement = new DriverSalarySettlement();
        settlement.setDriver(driver);
        settlement.setPeriodYear(form.getPeriodYear());
        settlement.setPeriodMonth(form.getPeriodMonth());
        settlement.setBaseAmount(baseAmount);
        settlement.setBhattaAmount(bhattaAmount);
        settlement.setAdvancesDeducted(advancesDeducted);
        settlement.setOtherDeductions(otherDeductions);
        settlement.setNetPayable(netPayable);
        settlement.setStatus(SettlementStatus.FINALIZED);
        settlement = settlementRepository.save(settlement);

        for (DriverAdvance advance : unsettledAdvances) {
            advance.setSettled(true);
            advance.setSettlement(settlement);
        }

        return settlement;
    }

    public DriverSalarySettlement markPaid(Long settlementId, MarkPaidForm form) {
        DriverSalarySettlement settlement = getOrThrow(settlementId);
        if (settlement.getStatus() == SettlementStatus.PAID) {
            throw new IllegalStateException("This settlement is already marked paid");
        }
        settlement.setStatus(SettlementStatus.PAID);
        settlement.setPaidDate(form.getPaidDate());
        settlement.setPaymentMode(form.getPaymentMode());
        return settlement;
    }
}
