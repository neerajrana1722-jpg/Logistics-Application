package com.logistics.app.invoice.web;

import com.logistics.app.customer.service.CustomerService;
import com.logistics.app.invoice.dto.InvoiceForm;
import com.logistics.app.invoice.dto.PaymentForm;
import com.logistics.app.invoice.entity.Invoice;
import com.logistics.app.invoice.entity.PaymentMode;
import com.logistics.app.invoice.service.InvoiceService;
import com.logistics.app.invoice.service.InvoicePdfService;
import com.logistics.app.settings.service.CompanySettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/invoices")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MANAGER','ACCOUNTANT')")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final CustomerService customerService;
    private final InvoicePdfService invoicePdfService;
    private final CompanySettingsService companySettingsService;

    @ModelAttribute
    public void addReferenceData(Model model) {
        model.addAttribute("paymentModes", PaymentMode.values());
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("invoices", invoiceService.findAll());
        return "invoice/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long customerId, Model model) {
        InvoiceForm form = new InvoiceForm();
        form.setCustomerId(customerId);
        model.addAttribute("form", form);
        model.addAttribute("customers", customerService.findAll());
        if (customerId != null) {
            model.addAttribute("billableTrips", invoiceService.findBillableTrips(customerId));
        }
        return "invoice/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") InvoiceForm form, BindingResult bindingResult,
                          Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("customers", customerService.findAll());
            if (form.getCustomerId() != null) {
                model.addAttribute("billableTrips", invoiceService.findBillableTrips(form.getCustomerId()));
            }
            return "invoice/form";
        }
        try {
            Invoice invoice = invoiceService.create(form);
            redirectAttributes.addFlashAttribute("success", "Invoice " + invoice.getInvoiceNumber() + " created.");
            return "redirect:/invoices/" + invoice.getId();
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("customers", customerService.findAll());
            if (form.getCustomerId() != null) {
                model.addAttribute("billableTrips", invoiceService.findBillableTrips(form.getCustomerId()));
            }
            return "invoice/form";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Invoice invoice = invoiceService.getOrThrow(id);
        model.addAttribute("invoice", invoice);
        model.addAttribute("lineItems", invoiceService.getLineItems(id));
        model.addAttribute("payments", invoiceService.getPayments(id));
        model.addAttribute("settled", invoiceService.getSettledAmount(id));
        model.addAttribute("outstanding", invoiceService.getOutstanding(invoice));
        model.addAttribute("paymentForm", new PaymentForm());
        return "invoice/view";
    }

    @GetMapping("/{id}/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        Invoice invoice = invoiceService.getOrThrow(id);
        byte[] pdf = invoicePdfService.generate(invoice, invoiceService.getLineItems(id), companySettingsService.get());
        String filename = invoice.getInvoiceNumber().replace("/", "-") + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/{id}/send")
    public String send(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            invoiceService.send(id);
            redirectAttributes.addFlashAttribute("success", "Invoice sent.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/invoices/" + id;
    }

    @PostMapping("/{id}/payments")
    public String recordPayment(@PathVariable Long id, @Valid @ModelAttribute("paymentForm") PaymentForm form,
                                 BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please provide a valid payment date, amount, and mode.");
            return "redirect:/invoices/" + id;
        }
        try {
            invoiceService.recordPayment(id, form);
            redirectAttributes.addFlashAttribute("success", "Payment recorded.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/invoices/" + id;
    }

    @GetMapping("/ledger/{customerId}")
    public String ledger(@PathVariable Long customerId, Model model) {
        model.addAttribute("customer", customerService.getOrThrow(customerId));

        java.util.List<com.logistics.app.invoice.dto.LedgerRow> rows = invoiceService.findByCustomer(customerId).stream()
                .map(inv -> {
                    java.math.BigDecimal outstanding = invoiceService.getOutstanding(inv);
                    long daysOverdue = outstanding.signum() > 0
                            ? Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(inv.getDueDate(), java.time.LocalDate.now()))
                            : 0;
                    return new com.logistics.app.invoice.dto.LedgerRow(inv, outstanding, daysOverdue);
                })
                .toList();
        model.addAttribute("rows", rows);

        java.math.BigDecimal totalOutstanding = rows.stream()
                .map(com.logistics.app.invoice.dto.LedgerRow::outstanding)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        model.addAttribute("totalOutstanding", totalOutstanding);

        return "invoice/ledger";
    }
}
