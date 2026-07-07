package com.logistics.app.report.dto;

import java.math.BigDecimal;

public record CustomerAgingRow(String customerName, BigDecimal current, BigDecimal days1to30,
                                BigDecimal days31to60, BigDecimal days61Plus, BigDecimal totalOutstanding) {
}
