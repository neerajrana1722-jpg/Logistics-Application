package com.logistics.app.customer.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerForm {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 200)
    private String name;

    @Pattern(regexp = "([0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z])?",
            message = "Enter a valid 15-character GSTIN")
    private String gstin;

    @Size(max = 300)
    private String address;

    private String stateCode;

    @Size(max = 150)
    private String contactPerson;

    private String contactPhone;

    @Min(value = 0, message = "Credit period cannot be negative")
    private int creditPeriodDays = 0;

    private boolean rcmApplicable = false;
}
