package com.logistics.app.invoice.dto;

import com.logistics.app.invoice.entity.Invoice;

import java.math.BigDecimal;

public record LedgerRow(Invoice invoice, BigDecimal outstanding, long daysOverdue) {
}
