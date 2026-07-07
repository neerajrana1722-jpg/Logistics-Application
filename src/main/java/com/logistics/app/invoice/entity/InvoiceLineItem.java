package com.logistics.app.invoice.entity;

import com.logistics.app.common.entity.SimpleAuditEntity;
import com.logistics.app.trip.entity.Trip;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Immutable snapshot of a billed trip (LR no, route, weight, rate, amount) taken at
 * invoice-generation time, so a later edit to the trip can never change an issued invoice.
 */
@Entity
@Table(name = "invoice_line_items")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false, of = "id")
public class InvoiceLineItem extends SimpleAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(name = "lr_number", nullable = false, length = 30)
    private String lrNumber;

    @Column(nullable = false, length = 400)
    private String route;

    @Column(name = "weight_tons", precision = 10, scale = 2)
    private BigDecimal weightTons;

    @Column(name = "rate_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal rateAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
}
