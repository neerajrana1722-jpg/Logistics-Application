package com.logistics.app.report.dto;

import java.math.BigDecimal;

public record DriverEarningsRow(String driverName, long tripCount, BigDecimal totalFreight) {
}
