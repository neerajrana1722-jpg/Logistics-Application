package com.logistics.app.salary.web;

import com.logistics.app.driver.service.DriverService;
import com.logistics.app.invoice.entity.PaymentMode;
import com.logistics.app.salary.dto.AdvanceForm;
import com.logistics.app.salary.dto.MarkPaidForm;
import com.logistics.app.salary.dto.SalaryStructureForm;
import com.logistics.app.salary.dto.SettlementGenerateForm;
import com.logistics.app.salary.entity.DriverSalarySettlement;
import com.logistics.app.salary.entity.SalaryType;
import com.logistics.app.salary.service.DriverAdvanceService;
import com.logistics.app.salary.service.SalaryStructureService;
import com.logistics.app.salary.service.SettlementExcelService;
import com.logistics.app.salary.service.SettlementPdfService;
import com.logistics.app.salary.service.SettlementService;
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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/salary")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
public class SalaryController {

    private final SettlementService settlementService;
    private final SalaryStructureService salaryStructureService;
    private final DriverAdvanceService driverAdvanceService;
    private final DriverService driverService;
    private final SettlementPdfService settlementPdfService;
    private final SettlementExcelService settlementExcelService;

    @ModelAttribute
    public void addReferenceData(Model model) {
        model.addAttribute("salaryTypes", SalaryType.values());
        model.addAttribute("paymentModes", PaymentMode.values());
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("settlements", settlementService.findAll());
        return "salary/list";
    }

    @GetMapping("/export")
    @ResponseBody
    public ResponseEntity<byte[]> exportExcel() {
        byte[] excel = settlementExcelService.export(settlementService.findAll());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"salary-settlements.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excel);
    }

    @GetMapping("/drivers/{driverId}")
    public String driverSalaryPage(@PathVariable Long driverId, Model model) {
        model.addAttribute("driver", driverService.getOrThrow(driverId));
        model.addAttribute("structureForm", salaryStructureService.findByDriver(driverId)
                .map(s -> {
                    SalaryStructureForm form = new SalaryStructureForm();
                    form.setSalaryType(s.getSalaryType());
                    form.setFixedMonthlyAmount(s.getFixedMonthlyAmount());
                    form.setPerTripRate(s.getPerTripRate());
                    form.setPerKmRate(s.getPerKmRate());
                    return form;
                })
                .orElseGet(SalaryStructureForm::new));
        model.addAttribute("advances", driverAdvanceService.findByDriver(driverId));
        model.addAttribute("advanceForm", new AdvanceForm());
        model.addAttribute("settlements", settlementService.findByDriver(driverId));
        return "salary/driver";
    }

    @PostMapping("/drivers/{driverId}/structure")
    public String saveStructure(@PathVariable Long driverId, @Valid @ModelAttribute("structureForm") SalaryStructureForm form,
                                 BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please select a valid salary type.");
            return "redirect:/salary/drivers/" + driverId;
        }
        salaryStructureService.upsert(driverId, form);
        redirectAttributes.addFlashAttribute("success", "Salary structure saved.");
        return "redirect:/salary/drivers/" + driverId;
    }

    @PostMapping("/drivers/{driverId}/advances")
    public String addAdvance(@PathVariable Long driverId, @Valid @ModelAttribute("advanceForm") AdvanceForm form,
                              BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please provide a valid advance date and amount.");
            return "redirect:/salary/drivers/" + driverId;
        }
        driverAdvanceService.create(driverId, form);
        redirectAttributes.addFlashAttribute("success", "Advance recorded.");
        return "redirect:/salary/drivers/" + driverId;
    }

    @GetMapping("/settlements/new")
    public String newSettlementForm(Model model) {
        model.addAttribute("form", new SettlementGenerateForm());
        model.addAttribute("drivers", driverService.findAll());
        return "salary/settlement-form";
    }

    @PostMapping("/settlements")
    public String generate(@Valid @ModelAttribute("form") SettlementGenerateForm form, BindingResult bindingResult,
                            Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("drivers", driverService.findAll());
            return "salary/settlement-form";
        }
        try {
            DriverSalarySettlement settlement = settlementService.generate(form);
            redirectAttributes.addFlashAttribute("success", "Settlement generated for " + settlement.getDriver().getName() + ".");
            return "redirect:/salary/settlements/" + settlement.getId();
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("drivers", driverService.findAll());
            return "salary/settlement-form";
        }
    }

    @GetMapping("/settlements/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("settlement", settlementService.getOrThrow(id));
        model.addAttribute("markPaidForm", new MarkPaidForm());
        return "salary/settlement-view";
    }

    @GetMapping("/settlements/{id}/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        DriverSalarySettlement settlement = settlementService.getOrThrow(id);
        byte[] pdf = settlementPdfService.generate(settlement);
        String filename = "settlement-" + settlement.getDriver().getName().replace(" ", "-") + "-"
                + settlement.getPeriodYear() + "-" + settlement.getPeriodMonth() + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/settlements/{id}/mark-paid")
    public String markPaid(@PathVariable Long id, @Valid @ModelAttribute("markPaidForm") MarkPaidForm form,
                            BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please provide a valid paid date and mode.");
            return "redirect:/salary/settlements/" + id;
        }
        try {
            settlementService.markPaid(id, form);
            redirectAttributes.addFlashAttribute("success", "Settlement marked paid.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/salary/settlements/" + id;
    }
}
