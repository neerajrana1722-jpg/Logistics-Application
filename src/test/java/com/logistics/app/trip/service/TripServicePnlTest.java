package com.logistics.app.trip.service;

import com.logistics.app.common.storage.FileStorageService;
import com.logistics.app.customer.repository.CustomerRepository;
import com.logistics.app.driver.repository.DriverRepository;
import com.logistics.app.trip.entity.Trip;
import com.logistics.app.trip.repository.TripCheckpointRepository;
import com.logistics.app.trip.repository.TripExpenseRepository;
import com.logistics.app.trip.repository.TripRepository;
import com.logistics.app.vehicle.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Trip P&L calc is one of the three calculations (P&L, GST, salary) the spec explicitly
 * calls out as needing unit test coverage.
 */
@ExtendWith(MockitoExtension.class)
class TripServicePnlTest {

    @Mock
    private TripRepository tripRepository;
    @Mock
    private TripCheckpointRepository checkpointRepository;
    @Mock
    private TripExpenseRepository expenseRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private DriverRepository driverRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private LrNumberGenerator lrNumberGenerator;
    @Mock
    private FileStorageService fileStorageService;
    @Mock
    private TripProperties tripProperties;

    private TripService tripService;

    @BeforeEach
    void setUp() {
        tripService = new TripService(tripRepository, checkpointRepository, expenseRepository, vehicleRepository,
                driverRepository, customerRepository, lrNumberGenerator, fileStorageService, tripProperties);
    }

    private Trip tripWithFreightAndAllocation(String freight, String driverCostAllocation) {
        Trip trip = new Trip();
        trip.setId(1L);
        trip.setFreightAmount(new BigDecimal(freight));
        trip.setDriverCostAllocation(new BigDecimal(driverCostAllocation));
        return trip;
    }

    @Test
    void pnl_isFreightMinusExpensesMinusDriverCostAllocation() {
        Trip trip = tripWithFreightAndAllocation("60000.00", "0.00");
        when(expenseRepository.sumAmountByTripId(1L)).thenReturn(new BigDecimal("9200.00"));

        BigDecimal pnl = tripService.calculatePnl(trip);

        assertThat(pnl).isEqualByComparingTo("50800.00");
    }

    @Test
    void pnl_subtractsDriverCostAllocationWhenPresent() {
        Trip trip = tripWithFreightAndAllocation("60000.00", "2000.00");
        when(expenseRepository.sumAmountByTripId(1L)).thenReturn(new BigDecimal("9200.00"));

        BigDecimal pnl = tripService.calculatePnl(trip);

        assertThat(pnl).isEqualByComparingTo("48800.00");
    }

    @Test
    void pnl_canGoNegativeWhenExpensesExceedFreight() {
        Trip trip = tripWithFreightAndAllocation("10000.00", "0.00");
        when(expenseRepository.sumAmountByTripId(1L)).thenReturn(new BigDecimal("15000.00"));

        BigDecimal pnl = tripService.calculatePnl(trip);

        assertThat(pnl).isEqualByComparingTo("-5000.00");
    }

    @Test
    void pnl_withZeroExpenses_equalsFreightMinusAllocation() {
        Trip trip = tripWithFreightAndAllocation("40000.00", "1000.00");
        when(expenseRepository.sumAmountByTripId(any())).thenReturn(BigDecimal.ZERO);

        BigDecimal pnl = tripService.calculatePnl(trip);

        assertThat(pnl).isEqualByComparingTo("39000.00");
    }
}
