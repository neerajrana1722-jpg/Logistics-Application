package com.logistics.app.report.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TripProfitabilityRow(String lrNumber, LocalDate tripDate, String vehicleRegistration,
                                    String driverName, BigDecimal freightAmount, BigDecimal totalExpenses,
                                    BigDecimal driverCostAllocation, BigDecimal pnl) {
}
