package com.logistics.app.vehicle.dto;

import com.logistics.app.vehicle.entity.VehicleDocumentType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Getter
@Setter
public class VehicleDocumentForm {

    @NotNull(message = "Document type is required")
    private VehicleDocumentType documentType;

    private String documentNumber;

    private LocalDate issueDate;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    private MultipartFile file;
}
