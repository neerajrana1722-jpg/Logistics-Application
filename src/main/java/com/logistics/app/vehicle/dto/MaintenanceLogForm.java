package com.logistics.app.vehicle.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class MaintenanceLogForm {

    @NotNull(message = "Service date is required")
    private LocalDate serviceDate;

    private Integer odometerReading;

    @NotNull(message = "Cost is required")
    private BigDecimal cost;

    private String workshop;

    private LocalDate nextServiceDue;

    private String notes;
}
