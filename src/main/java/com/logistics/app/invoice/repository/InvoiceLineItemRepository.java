package com.logistics.app.invoice.repository;

import com.logistics.app.invoice.entity.InvoiceLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InvoiceLineItemRepository extends JpaRepository<InvoiceLineItem, Long> {

    @Query("select li from InvoiceLineItem li join fetch li.trip where li.invoice.id = :invoiceId order by li.id")
    List<InvoiceLineItem> findByInvoiceId(Long invoiceId);
}
