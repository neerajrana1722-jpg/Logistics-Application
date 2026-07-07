package com.logistics.app.driver.dto;

import com.logistics.app.driver.entity.DriverStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Getter
@Setter
public class DriverForm {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "\\+?[0-9 -]{7,20}", message = "Enter a valid phone number")
    private String phone;

    @Size(max = 300)
    private String address;

    @NotBlank(message = "License number is required")
    @Size(max = 30)
    private String licenseNumber;

    @NotNull(message = "License expiry is required")
    private LocalDate licenseExpiry;

    @Pattern(regexp = "(\\d{12})?", message = "Aadhaar number must be exactly 12 digits")
    private String aadhaarNumber;

    private LocalDate joiningDate;

    private MultipartFile photo;

    @Size(max = 150)
    private String emergencyContactName;

    @Pattern(regexp = "(\\+?[0-9 -]{7,20})?", message = "Enter a valid phone number")
    private String emergencyContactPhone;

    @NotNull
    private DriverStatus status = DriverStatus.AVAILABLE;
}
