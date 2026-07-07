package com.logistics.app.trip.dto;

import com.logistics.app.trip.entity.TripExpenseType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class ExpenseForm {

    @NotNull(message = "Expense type is required")
    private TripExpenseType expenseType;

    @NotNull(message = "Expense date is required")
    private LocalDate expenseDate;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than zero")
    private BigDecimal amount;

    private BigDecimal litres;

    private String pumpName;

    private MultipartFile receipt;

    private String notes;
}
