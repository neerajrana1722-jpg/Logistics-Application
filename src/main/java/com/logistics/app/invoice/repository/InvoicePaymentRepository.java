package com.logistics.app.invoice.repository;

import com.logistics.app.invoice.entity.InvoicePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface InvoicePaymentRepository extends JpaRepository<InvoicePayment, Long> {

    List<InvoicePayment> findByInvoiceIdOrderByPaymentDateDesc(Long invoiceId);

    @Query("""
            select coalesce(sum(p.amount + p.tdsAmount), 0) from InvoicePayment p where p.invoice.id = :invoiceId
            """)
    BigDecimal sumSettledByInvoiceId(Long invoiceId);
}
