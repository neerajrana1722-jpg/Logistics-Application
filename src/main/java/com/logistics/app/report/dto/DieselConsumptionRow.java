package com.logistics.app.report.dto;

import java.math.BigDecimal;

public record DieselConsumptionRow(String registrationNumber, BigDecimal totalLitres, BigDecimal totalDistanceKm,
                                    BigDecimal kmPerLitre) {
}
