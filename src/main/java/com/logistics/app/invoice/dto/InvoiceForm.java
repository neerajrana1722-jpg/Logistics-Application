package com.logistics.app.invoice.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class InvoiceForm {

    @NotNull(message = "Customer is required")
    private Long customerId;

    @NotEmpty(message = "Select at least one trip to invoice")
    private List<Long> tripIds;

    @NotNull(message = "Invoice date is required")
    private LocalDate invoiceDate = LocalDate.now();
}
