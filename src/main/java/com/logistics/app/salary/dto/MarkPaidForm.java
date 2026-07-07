package com.logistics.app.salary.dto;

import com.logistics.app.invoice.entity.PaymentMode;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MarkPaidForm {

    @NotNull(message = "Paid date is required")
    private LocalDate paidDate = LocalDate.now();

    @NotNull(message = "Payment mode is required")
    private PaymentMode paymentMode;
}
