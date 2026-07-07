package com.logistics.app.salary.dto;

import com.logistics.app.salary.entity.SalaryType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SalaryStructureForm {

    @NotNull(message = "Salary type is required")
    private SalaryType salaryType;

    private BigDecimal fixedMonthlyAmount;

    private BigDecimal perTripRate;

    private BigDecimal perKmRate;
}
