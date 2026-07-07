package com.logistics.app.trip.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class TripForm {

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    @NotNull(message = "Driver is required")
    private Long driverId;

    @NotBlank(message = "Source is required")
    private String source;

    @NotBlank(message = "Destination is required")
    private String destination;

    private String routeVia;

    @NotNull(message = "Consignor is required")
    private Long consignorId;

    @NotNull(message = "Consignee is required")
    private Long consigneeId;

    private String materialDescription;

    @DecimalMin(value = "0.0", message = "Weight cannot be negative")
    private BigDecimal weightTons;

    @DecimalMin(value = "0.0", message = "Distance cannot be negative")
    private BigDecimal distanceKm;

    @NotNull(message = "Freight amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Freight amount must be greater than zero")
    private BigDecimal freightAmount;

    @DecimalMin(value = "0.0", message = "Advance paid cannot be negative")
    private BigDecimal advancePaid = BigDecimal.ZERO;

    @NotNull(message = "Trip date is required")
    private LocalDate tripDate = LocalDate.now();
}
