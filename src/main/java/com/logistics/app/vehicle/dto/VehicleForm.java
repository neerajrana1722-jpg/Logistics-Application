package com.logistics.app.vehicle.dto;

import com.logistics.app.vehicle.entity.OwnerType;
import com.logistics.app.vehicle.entity.VehicleStatus;
import com.logistics.app.vehicle.entity.VehicleType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class VehicleForm {

    private Long id;

    @NotBlank(message = "Registration number is required")
    @Size(max = 20, message = "Registration number must be at most 20 characters")
    private String registrationNumber;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @Digits(integer = 6, fraction = 2, message = "Capacity must be a valid number with up to 2 decimal places")
    private BigDecimal capacityTons;

    @Size(max = 100)
    private String model;

    @Min(value = 1980, message = "Manufacture year looks invalid")
    @Max(value = 2100, message = "Manufacture year looks invalid")
    private Integer manufactureYear;

    @Size(max = 50)
    private String chassisNumber;

    @Size(max = 50)
    private String engineNumber;

    @NotNull(message = "Owner type is required")
    private OwnerType ownerType;

    @NotNull
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    @Size(max = 200)
    private String currentLocation;
}
