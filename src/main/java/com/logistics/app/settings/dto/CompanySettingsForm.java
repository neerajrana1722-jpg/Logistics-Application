package com.logistics.app.settings.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Getter
@Setter
public class CompanySettingsForm {

    @NotBlank(message = "Company name is required")
    private String companyName;

    private String address;

    private String gstin;

    private String stateCode;

    private String bankName;

    private String bankAccountNumber;

    private String bankIfsc;

    private MultipartFile logo;

    @NotNull
    @DecimalMin(value = "0.0", message = "GST rate cannot be negative")
    private BigDecimal defaultGstRatePercent;
}
