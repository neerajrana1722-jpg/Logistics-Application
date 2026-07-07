package com.logistics.app.driver.web;

import com.logistics.app.driver.dto.DriverForm;
import com.logistics.app.driver.entity.Driver;
import com.logistics.app.driver.entity.DriverStatus;
import com.logistics.app.driver.service.DriverService;
import com.logistics.app.vehicle.service.VehicleService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/drivers")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
public class DriverController {

    private final DriverService driverService;
    private final VehicleService vehicleService;

    @ModelAttribute
    public void addReferenceData(Model model) {
        model.addAttribute("statuses", DriverStatus.values());
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("drivers", driverService.findAll());
        return "driver/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String newForm(Model model) {
        model.addAttribute("form", new DriverForm());
        return "driver/form";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String create(@Valid @ModelAttribute("form") DriverForm form, BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        validateUniqueLicense(form, bindingResult, null);
        if (bindingResult.hasErrors()) {
            return "driver/form";
        }
        Driver driver = driverService.create(form);
        redirectAttributes.addFlashAttribute("success", "Driver " + driver.getName() + " created.");
        return "redirect:/drivers";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Driver driver = driverService.getOrThrow(id);
        model.addAttribute("driver", driver);
        model.addAttribute("assignments", driverService.getAssignmentHistory(id));
        model.addAttribute("vehicles", vehicleService.findAll());
        return "driver/view";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String editForm(@PathVariable Long id, Model model) {
        Driver driver = driverService.getOrThrow(id);
        DriverForm form = new DriverForm();
        form.setId(driver.getId());
        form.setName(driver.getName());
        form.setPhone(driver.getPhone());
        form.setAddress(driver.getAddress());
        form.setLicenseNumber(driver.getLicenseNumber());
        form.setLicenseExpiry(driver.getLicenseExpiry());
        form.setAadhaarNumber(driver.getAadhaarNumber());
        form.setJoiningDate(driver.getJoiningDate());
        form.setEmergencyContactName(driver.getEmergencyContactName());
        form.setEmergencyContactPhone(driver.getEmergencyContactPhone());
        form.setStatus(driver.getStatus());
        model.addAttribute("form", form);
        return "driver/form";
    }

    @PostMapping("/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") DriverForm form,
                          BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        validateUniqueLicense(form, bindingResult, id);
        if (bindingResult.hasErrors()) {
            return "driver/form";
        }
        Driver driver = driverService.update(id, form);
        redirectAttributes.addFlashAttribute("success", "Driver " + driver.getName() + " updated.");
        return "redirect:/drivers/" + id;
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        driverService.softDelete(id);
        redirectAttributes.addFlashAttribute("success", "Driver removed.");
        return "redirect:/drivers";
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String assignVehicle(@PathVariable Long id, @RequestParam Long vehicleId,
                                 RedirectAttributes redirectAttributes) {
        driverService.assignVehicle(id, vehicleId);
        redirectAttributes.addFlashAttribute("success", "Vehicle assigned.");
        return "redirect:/drivers/" + id;
    }

    @PostMapping("/{id}/unassign")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String unassignVehicle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        driverService.unassignVehicle(id);
        redirectAttributes.addFlashAttribute("success", "Vehicle unassigned.");
        return "redirect:/drivers/" + id;
    }

    private void validateUniqueLicense(DriverForm form, BindingResult bindingResult, Long excludeId) {
        if (form.getLicenseNumber() != null
                && driverService.isLicenseNumberTaken(form.getLicenseNumber().toUpperCase(), excludeId)) {
            bindingResult.addError(new FieldError("form", "licenseNumber",
                    "A driver with this license number already exists"));
        }
    }
}
