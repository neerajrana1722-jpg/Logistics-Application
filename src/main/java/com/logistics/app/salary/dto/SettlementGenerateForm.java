package com.logistics.app.salary.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SettlementGenerateForm {

    @NotNull(message = "Driver is required")
    private Long driverId;

    @NotNull(message = "Year is required")
    @Min(2000)
    @Max(2100)
    private Integer periodYear;

    @NotNull(message = "Month is required")
    @Min(1)
    @Max(12)
    private Integer periodMonth;

    @DecimalMin(value = "0.0", message = "Deductions cannot be negative")
    private BigDecimal otherDeductions = BigDecimal.ZERO;
}
