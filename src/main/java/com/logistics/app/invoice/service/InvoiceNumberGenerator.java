package com.logistics.app.invoice.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Generates gap-free, financial-year-scoped invoice numbers (INV/2026-27/0001).
 *
 * Unlike the trip LR sequence (a plain Postgres SEQUENCE, where an occasional gap from a
 * rolled-back transaction is acceptable), invoice numbers are a GST legal document and must
 * never have gaps or duplicates. The UPDATE ... RETURNING statement below takes an implicit
 * row lock on the financial-year counter for the rest of the transaction, so two concurrent
 * invoice creations serialize on that row instead of racing onto the same number - and if
 * either transaction rolls back, the increment rolls back with it (no burned numbers).
 */
@Component
public class InvoiceNumberGenerator {

    private final JdbcTemplate jdbcTemplate;

    public InvoiceNumberGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public String next() {
        String financialYear = currentFinancialYear();

        jdbcTemplate.update(
                "INSERT INTO invoice_sequences (financial_year, last_number) VALUES (?, 0) ON CONFLICT (financial_year) DO NOTHING",
                financialYear);

        Long nextNumber = jdbcTemplate.queryForObject(
                "UPDATE invoice_sequences SET last_number = last_number + 1 WHERE financial_year = ? RETURNING last_number",
                Long.class, financialYear);

        return "INV/" + financialYear + "/" + String.format("%04d", nextNumber);
    }

    private String currentFinancialYear() {
        LocalDate today = LocalDate.now();
        int startYear = today.getMonthValue() >= 4 ? today.getYear() : today.getYear() - 1;
        int endYearShort = (startYear + 1) % 100;
        return startYear + "-" + String.format("%02d", endYearShort);
    }
}
