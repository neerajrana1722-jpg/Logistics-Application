package com.logistics.app.invoice.dto;

import com.logistics.app.invoice.entity.PaymentMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PaymentForm {

    @NotNull(message = "Payment date is required")
    private LocalDate paymentDate = LocalDate.now();

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Payment mode is required")
    private PaymentMode mode;

    @DecimalMin(value = "0.0", message = "TDS cannot be negative")
    private BigDecimal tdsAmount = BigDecimal.ZERO;

    private String referenceNumber;

    private String notes;
}
