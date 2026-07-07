package com.logistics.app.invoice.service;

import com.logistics.app.customer.entity.Customer;
import com.logistics.app.customer.repository.CustomerRepository;
import com.logistics.app.invoice.dto.InvoiceForm;
import com.logistics.app.invoice.dto.PaymentForm;
import com.logistics.app.invoice.entity.Invoice;
import com.logistics.app.invoice.entity.InvoiceLineItem;
import com.logistics.app.invoice.entity.InvoicePayment;
import com.logistics.app.invoice.entity.InvoiceStatus;
import com.logistics.app.invoice.repository.InvoiceLineItemRepository;
import com.logistics.app.invoice.repository.InvoicePaymentRepository;
import com.logistics.app.invoice.repository.InvoiceRepository;
import com.logistics.app.settings.entity.CompanySettings;
import com.logistics.app.settings.service.CompanySettingsService;
import com.logistics.app.trip.entity.Trip;
import com.logistics.app.trip.repository.TripRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceLineItemRepository lineItemRepository;
    private final InvoicePaymentRepository paymentRepository;
    private final TripRepository tripRepository;
    private final CustomerRepository customerRepository;
    private final CompanySettingsService companySettingsService;
    private final InvoiceNumberGenerator invoiceNumberGenerator;

    @Transactional(readOnly = true)
    public List<Trip> findBillableTrips(Long customerId) {
        return tripRepository.findBillableTripsForCustomer(customerId);
    }

    @Transactional
    public List<Invoice> findAll() {
        refreshOverdueStatuses();
        return invoiceRepository.findAllActive();
    }

    @Transactional
    public Invoice getOrThrow(Long id) {
        refreshOverdueStatuses();
        return invoiceRepository.findByIdActive(id)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Invoice> findByCustomer(Long customerId) {
        return invoiceRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<InvoiceLineItem> getLineItems(Long invoiceId) {
        return lineItemRepository.findByInvoiceId(invoiceId);
    }

    @Transactional(readOnly = true)
    public List<InvoicePayment> getPayments(Long invoiceId) {
        return paymentRepository.findByInvoiceIdOrderByPaymentDateDesc(invoiceId);
    }

    @Transactional(readOnly = true)
    public BigDecimal getSettledAmount(Long invoiceId) {
        return paymentRepository.sumSettledByInvoiceId(invoiceId);
    }

    @Transactional(readOnly = true)
    public BigDecimal getOutstanding(Invoice invoice) {
        return invoice.getTotalAmount().subtract(paymentRepository.sumSettledByInvoiceId(invoice.getId()));
    }

    public Invoice create(InvoiceForm form) {
        Customer customer = customerRepository.findByIdAndDeletedFalse(form.getCustomerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + form.getCustomerId()));

        List<Trip> billableTrips = tripRepository.findBillableTripsForCustomer(form.getCustomerId());
        Set<Long> billableIds = billableTrips.stream().map(Trip::getId).collect(Collectors.toSet());
        Set<Long> requestedIds = Set.copyOf(form.getTripIds());
        if (!billableIds.containsAll(requestedIds)) {
            throw new IllegalStateException(
                    "One or more selected trips are not billable for this customer (already invoiced, not closed, or belong to a different customer)");
        }

        List<Trip> selectedTrips = billableTrips.stream()
                .filter(t -> requestedIds.contains(t.getId()))
                .toList();

        BigDecimal subtotal = selectedTrips.stream()
                .map(Trip::getFreightAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        CompanySettings companySettings = companySettingsService.get();
        GstBreakdown gst = computeGst(subtotal, customer, companySettings);

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumberGenerator.next());
        invoice.setCustomer(customer);
        invoice.setInvoiceDate(form.getInvoiceDate());
        invoice.setDueDate(form.getInvoiceDate().plusDays(customer.getCreditPeriodDays()));
        invoice.setPlaceOfSupply(customer.getState());
        invoice.setRcmApplicable(customer.isRcmApplicable());
        invoice.setSubtotalAmount(subtotal);
        invoice.setCgstAmount(gst.cgst());
        invoice.setSgstAmount(gst.sgst());
        invoice.setIgstAmount(gst.igst());
        invoice.setTotalAmount(subtotal.add(gst.cgst()).add(gst.sgst()).add(gst.igst()));
        invoice.setStatus(InvoiceStatus.DRAFT);
        invoice = invoiceRepository.save(invoice);

        for (Trip trip : selectedTrips) {
            InvoiceLineItem lineItem = new InvoiceLineItem();
            lineItem.setInvoice(invoice);
            lineItem.setTrip(trip);
            lineItem.setLrNumber(trip.getLrNumber());
            lineItem.setRoute(trip.getSource() + " -> " + trip.getDestination());
            lineItem.setWeightTons(trip.getWeightTons());
            lineItem.setRateAmount(trip.getFreightAmount());
            lineItem.setAmount(trip.getFreightAmount());
            lineItemRepository.save(lineItem);
        }

        return invoice;
    }

    /** Package-private (not private) so the GST calculation can be unit-tested directly. */
    record GstBreakdown(BigDecimal cgst, BigDecimal sgst, BigDecimal igst) {
    }

    /**
     * Reverse Charge Mechanism (common in the transport sector) shifts GST liability to the
     * recipient, so an RCM invoice carries zero tax with a note on the PDF; otherwise the
     * split is CGST+SGST for intra-state and IGST for inter-state, per the customer's state
     * relative to the company's registered state.
     */
    GstBreakdown computeGst(BigDecimal subtotal, Customer customer, CompanySettings companySettings) {
        if (customer.isRcmApplicable()) {
            return new GstBreakdown(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        BigDecimal rate = companySettings.getDefaultGstRatePercent();
        BigDecimal totalTax = subtotal.multiply(rate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        boolean intraState = companySettings.getState() != null && customer.getState() != null
                && companySettings.getState().getGstStateCode().equals(customer.getState().getGstStateCode());

        if (intraState) {
            BigDecimal half = totalTax.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
            return new GstBreakdown(half, half, BigDecimal.ZERO);
        }
        return new GstBreakdown(BigDecimal.ZERO, BigDecimal.ZERO, totalTax);
    }

    public Invoice send(Long invoiceId) {
        Invoice invoice = getOrThrow(invoiceId);
        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw new IllegalStateException("Only a Draft invoice can be sent (currently " + invoice.getStatus() + ")");
        }
        invoice.setStatus(InvoiceStatus.SENT);
        return invoice;
    }

    /**
     * Pessimistic write lock on the invoice row for the duration of the transaction, so two
     * payments recorded concurrently against the same invoice can't both read the same
     * "settled so far" total and race each other into an inconsistent status.
     */
    public InvoicePayment recordPayment(Long invoiceId, PaymentForm form) {
        Invoice invoice = invoiceRepository.findByIdForUpdate(invoiceId)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found: " + invoiceId));

        if (invoice.getStatus() == InvoiceStatus.DRAFT) {
            throw new IllegalStateException("Send the invoice before recording payments against it");
        }
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new IllegalStateException("This invoice is already fully paid");
        }

        InvoicePayment payment = new InvoicePayment();
        payment.setInvoice(invoice);
        payment.setPaymentDate(form.getPaymentDate());
        payment.setAmount(form.getAmount());
        payment.setMode(form.getMode());
        payment.setTdsAmount(form.getTdsAmount() == null ? BigDecimal.ZERO : form.getTdsAmount());
        payment.setReferenceNumber(form.getReferenceNumber());
        payment.setNotes(form.getNotes());
        payment = paymentRepository.save(payment);

        applyStatusFromSettlement(invoice);
        return payment;
    }

    private void applyStatusFromSettlement(Invoice invoice) {
        BigDecimal settled = paymentRepository.sumSettledByInvoiceId(invoice.getId());
        if (settled.compareTo(invoice.getTotalAmount()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else if (LocalDate.now().isAfter(invoice.getDueDate())) {
            invoice.setStatus(InvoiceStatus.OVERDUE);
        } else if (settled.signum() > 0) {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }
    }

    /** Lazily flips SENT/PARTIALLY_PAID invoices whose due date has passed to OVERDUE on read. */
    private void refreshOverdueStatuses() {
        List<Invoice> candidates = invoiceRepository.findOverdueCandidates(LocalDate.now());
        candidates.forEach(inv -> inv.setStatus(InvoiceStatus.OVERDUE));
    }
}
