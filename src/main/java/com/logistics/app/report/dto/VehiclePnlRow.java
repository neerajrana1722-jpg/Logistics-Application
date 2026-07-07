package com.logistics.app.report.dto;

import java.math.BigDecimal;

public record VehiclePnlRow(String registrationNumber, long tripCount, BigDecimal totalFreight,
                             BigDecimal totalExpenses, BigDecimal totalPnl) {
}
