package com.logistics.app.settings.web;

import com.logistics.app.customer.service.CustomerService;
import com.logistics.app.settings.dto.CompanySettingsForm;
import com.logistics.app.settings.entity.CompanySettings;
import com.logistics.app.settings.service.CompanySettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/settings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SettingsController {

    private final CompanySettingsService companySettingsService;
    private final CustomerService customerService;

    @ModelAttribute("states")
    public java.util.List<com.logistics.app.customer.entity.StateCode> states() {
        return customerService.findAllStates();
    }

    @GetMapping
    public String view(Model model) {
        CompanySettings settings = companySettingsService.get();
        CompanySettingsForm form = new CompanySettingsForm();
        form.setCompanyName(settings.getCompanyName());
        form.setAddress(settings.getAddress());
        form.setGstin(settings.getGstin());
        form.setStateCode(settings.getState() != null ? settings.getState().getGstStateCode() : null);
        form.setBankName(settings.getBankName());
        form.setBankAccountNumber(settings.getBankAccountNumber());
        form.setBankIfsc(settings.getBankIfsc());
        form.setDefaultGstRatePercent(settings.getDefaultGstRatePercent());
        model.addAttribute("form", form);
        model.addAttribute("settings", settings);
        return "settings/form";
    }

    @PostMapping
    public String update(@Valid @ModelAttribute("form") CompanySettingsForm form, BindingResult bindingResult,
                          Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("settings", companySettingsService.get());
            return "settings/form";
        }
        companySettingsService.update(form);
        redirectAttributes.addFlashAttribute("success", "Company settings updated.");
        return "redirect:/settings";
    }
}
