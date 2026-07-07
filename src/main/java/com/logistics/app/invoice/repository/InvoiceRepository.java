package com.logistics.app.invoice.repository;

import com.logistics.app.invoice.entity.Invoice;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Query("""
            select i from Invoice i
            join fetch i.customer join fetch i.placeOfSupply
            where i.deleted = false order by i.id desc
            """)
    List<Invoice> findAllActive();

    @Query("""
            select i from Invoice i
            join fetch i.customer join fetch i.placeOfSupply
            where i.id = :id and i.deleted = false
            """)
    Optional<Invoice> findByIdActive(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Invoice i where i.id = :id and i.deleted = false")
    Optional<Invoice> findByIdForUpdate(Long id);

    @Query("""
            select i from Invoice i
            join fetch i.placeOfSupply
            where i.customer.id = :customerId and i.deleted = false order by i.invoiceDate desc
            """)
    List<Invoice> findByCustomerId(Long customerId);

    @Query("""
            select i from Invoice i
            where i.status in ('SENT','PARTIALLY_PAID') and i.dueDate < :today and i.deleted = false
            """)
    List<Invoice> findOverdueCandidates(java.time.LocalDate today);

    @Query("""
            select i from Invoice i join fetch i.customer
            where i.deleted = false and i.invoiceDate between :start and :end
            """)
    List<Invoice> findByInvoiceDateBetween(java.time.LocalDate start, java.time.LocalDate end);
}
