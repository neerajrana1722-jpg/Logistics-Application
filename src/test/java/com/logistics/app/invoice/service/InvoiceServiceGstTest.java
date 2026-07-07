package com.logistics.app.invoice.service;

import com.logistics.app.customer.entity.Customer;
import com.logistics.app.customer.entity.StateCode;
import com.logistics.app.customer.repository.CustomerRepository;
import com.logistics.app.invoice.repository.InvoiceLineItemRepository;
import com.logistics.app.invoice.repository.InvoicePaymentRepository;
import com.logistics.app.invoice.repository.InvoiceRepository;
import com.logistics.app.settings.entity.CompanySettings;
import com.logistics.app.settings.service.CompanySettingsService;
import com.logistics.app.trip.repository.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * GST calc is one of the three calculations (P&L, GST, salary) the spec explicitly calls
 * out as needing unit test coverage. computeGst is package-private specifically so this
 * test can exercise it directly instead of going through the full create() flow.
 */
@ExtendWith(MockitoExtension.class)
class InvoiceServiceGstTest {

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private InvoiceLineItemRepository lineItemRepository;
    @Mock
    private InvoicePaymentRepository paymentRepository;
    @Mock
    private TripRepository tripRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private CompanySettingsService companySettingsService;
    @Mock
    private InvoiceNumberGenerator invoiceNumberGenerator;

    private InvoiceService invoiceService;

    private StateCode maharashtra;
    private StateCode karnataka;
    private CompanySettings companyInMaharashtra;

    @BeforeEach
    void setUp() {
        invoiceService = new InvoiceService(invoiceRepository, lineItemRepository, paymentRepository, tripRepository,
                customerRepository, companySettingsService, invoiceNumberGenerator);

        maharashtra = new StateCode();
        maharashtra.setGstStateCode("27");
        maharashtra.setStateName("Maharashtra");

        karnataka = new StateCode();
        karnataka.setGstStateCode("29");
        karnataka.setStateName("Karnataka");

        companyInMaharashtra = new CompanySettings();
        companyInMaharashtra.setState(maharashtra);
        companyInMaharashtra.setDefaultGstRatePercent(new BigDecimal("5.00"));
    }

    private Customer customer(StateCode state, boolean rcm) {
        Customer customer = new Customer();
        customer.setState(state);
        customer.setRcmApplicable(rcm);
        return customer;
    }

    @Test
    void rcmApplicable_hasZeroTaxRegardlessOfState() {
        InvoiceService.GstBreakdown gst = invoiceService.computeGst(
                new BigDecimal("40000.00"), customer(karnataka, true), companyInMaharashtra);

        assertThat(gst.cgst()).isEqualByComparingTo("0.00");
        assertThat(gst.sgst()).isEqualByComparingTo("0.00");
        assertThat(gst.igst()).isEqualByComparingTo("0.00");
    }

    @Test
    void sameStateAsCompany_splitsCgstAndSgstEqually() {
        InvoiceService.GstBreakdown gst = invoiceService.computeGst(
                new BigDecimal("40000.00"), customer(maharashtra, false), companyInMaharashtra);

        assertThat(gst.cgst()).isEqualByComparingTo("1000.00");
        assertThat(gst.sgst()).isEqualByComparingTo("1000.00");
        assertThat(gst.igst()).isEqualByComparingTo("0.00");
    }

    @Test
    void differentStateFromCompany_chargesIgstOnly() {
        InvoiceService.GstBreakdown gst = invoiceService.computeGst(
                new BigDecimal("40000.00"), customer(karnataka, false), companyInMaharashtra);

        assertThat(gst.cgst()).isEqualByComparingTo("0.00");
        assertThat(gst.sgst()).isEqualByComparingTo("0.00");
        assertThat(gst.igst()).isEqualByComparingTo("2000.00");
    }

    @Test
    void customerWithNullState_isTreatedAsInterState() {
        InvoiceService.GstBreakdown gst = invoiceService.computeGst(
                new BigDecimal("10000.00"), customer(null, false), companyInMaharashtra);

        assertThat(gst.igst()).isEqualByComparingTo("500.00");
        assertThat(gst.cgst()).isEqualByComparingTo("0.00");
    }
}
