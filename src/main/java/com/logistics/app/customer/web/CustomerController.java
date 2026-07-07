package com.logistics.app.customer.web;

import com.logistics.app.customer.dto.CustomerForm;
import com.logistics.app.customer.dto.RouteRateForm;
import com.logistics.app.customer.entity.Customer;
import com.logistics.app.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customers")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MANAGER','ACCOUNTANT')")
public class CustomerController {

    private final CustomerService customerService;

    @ModelAttribute("states")
    public java.util.List<com.logistics.app.customer.entity.StateCode> states() {
        return customerService.findAllStates();
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("customers", customerService.findAll());
        return "customer/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String newForm(Model model) {
        model.addAttribute("form", new CustomerForm());
        return "customer/form";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String create(@Valid @ModelAttribute("form") CustomerForm form, BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        validateUniqueGstin(form, bindingResult, null);
        if (bindingResult.hasErrors()) {
            return "customer/form";
        }
        Customer customer = customerService.create(form);
        redirectAttributes.addFlashAttribute("success", "Customer " + customer.getName() + " created.");
        return "redirect:/customers";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Customer customer = customerService.getOrThrow(id);
        model.addAttribute("customer", customer);
        model.addAttribute("rates", customerService.getRouteRates(id));
        model.addAttribute("rateForm", new RouteRateForm());
        return "customer/view";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String editForm(@PathVariable Long id, Model model) {
        Customer customer = customerService.getOrThrow(id);
        CustomerForm form = new CustomerForm();
        form.setId(customer.getId());
        form.setName(customer.getName());
        form.setGstin(customer.getGstin());
        form.setAddress(customer.getAddress());
        form.setStateCode(customer.getState() != null ? customer.getState().getGstStateCode() : null);
        form.setContactPerson(customer.getContactPerson());
        form.setContactPhone(customer.getContactPhone());
        form.setCreditPeriodDays(customer.getCreditPeriodDays());
        form.setRcmApplicable(customer.isRcmApplicable());
        model.addAttribute("form", form);
        return "customer/form";
    }

    @PostMapping("/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") CustomerForm form,
                          BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        validateUniqueGstin(form, bindingResult, id);
        if (bindingResult.hasErrors()) {
            return "customer/form";
        }
        Customer customer = customerService.update(id, form);
        redirectAttributes.addFlashAttribute("success", "Customer " + customer.getName() + " updated.");
        return "redirect:/customers/" + id;
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        customerService.softDelete(id);
        redirectAttributes.addFlashAttribute("success", "Customer removed.");
        return "redirect:/customers";
    }

    @PostMapping("/{id}/rates")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String upsertRate(@PathVariable Long id, @Valid @ModelAttribute("rateForm") RouteRateForm form,
                              BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please provide a valid source, destination, and rate.");
            return "redirect:/customers/" + id;
        }
        customerService.upsertRouteRate(id, form);
        redirectAttributes.addFlashAttribute("success", "Rate saved.");
        return "redirect:/customers/" + id;
    }

    private void validateUniqueGstin(CustomerForm form, BindingResult bindingResult, Long excludeId) {
        String gstin = form.getGstin();
        if (gstin != null && !gstin.isBlank() && customerService.isGstinTaken(gstin.toUpperCase(), excludeId)) {
            bindingResult.addError(new FieldError("form", "gstin", "A customer with this GSTIN already exists"));
        }
    }
}
