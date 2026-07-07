package com.logistics.app.vehicle.web;

import com.logistics.app.vehicle.dto.MaintenanceLogForm;
import com.logistics.app.vehicle.dto.VehicleDocumentForm;
import com.logistics.app.vehicle.dto.VehicleForm;
import com.logistics.app.vehicle.entity.OwnerType;
import com.logistics.app.vehicle.entity.Vehicle;
import com.logistics.app.vehicle.entity.VehicleDocumentType;
import com.logistics.app.vehicle.entity.VehicleStatus;
import com.logistics.app.vehicle.entity.VehicleType;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vehicles")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
public class VehicleController {

    private final VehicleService vehicleService;

    @ModelAttribute
    public void addReferenceData(Model model) {
        model.addAttribute("vehicleTypes", VehicleType.values());
        model.addAttribute("ownerTypes", OwnerType.values());
        model.addAttribute("statuses", VehicleStatus.values());
        model.addAttribute("documentTypes", VehicleDocumentType.values());
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("vehicles", vehicleService.findAll());
        return "vehicle/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String newForm(Model model) {
        model.addAttribute("form", new VehicleForm());
        return "vehicle/form";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String create(@Valid @ModelAttribute("form") VehicleForm form, BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        validateUniqueRegistration(form, bindingResult);
        if (bindingResult.hasErrors()) {
            return "vehicle/form";
        }
        Vehicle vehicle = vehicleService.create(form);
        redirectAttributes.addFlashAttribute("success", "Vehicle " + vehicle.getRegistrationNumber() + " created.");
        return "redirect:/vehicles";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Vehicle vehicle = vehicleService.getOrThrow(id);
        model.addAttribute("vehicle", vehicle);
        model.addAttribute("documents", vehicleService.getDocuments(id));
        model.addAttribute("maintenanceLogs", vehicleService.getMaintenanceLog(id));
        model.addAttribute("documentForm", new VehicleDocumentForm());
        model.addAttribute("maintenanceForm", new MaintenanceLogForm());
        return "vehicle/view";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String editForm(@PathVariable Long id, Model model) {
        Vehicle vehicle = vehicleService.getOrThrow(id);
        VehicleForm form = new VehicleForm();
        form.setId(vehicle.getId());
        form.setRegistrationNumber(vehicle.getRegistrationNumber());
        form.setVehicleType(vehicle.getVehicleType());
        form.setCapacityTons(vehicle.getCapacityTons());
        form.setModel(vehicle.getModel());
        form.setManufactureYear(vehicle.getManufactureYear());
        form.setChassisNumber(vehicle.getChassisNumber());
        form.setEngineNumber(vehicle.getEngineNumber());
        form.setOwnerType(vehicle.getOwnerType());
        form.setStatus(vehicle.getStatus());
        form.setCurrentLocation(vehicle.getCurrentLocation());
        model.addAttribute("form", form);
        return "vehicle/form";
    }

    @PostMapping("/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") VehicleForm form,
                          BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        validateUniqueRegistration(form, bindingResult, id);
        if (bindingResult.hasErrors()) {
            return "vehicle/form";
        }
        Vehicle vehicle = vehicleService.update(id, form);
        redirectAttributes.addFlashAttribute("success", "Vehicle " + vehicle.getRegistrationNumber() + " updated.");
        return "redirect:/vehicles/" + id;
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        vehicleService.softDelete(id);
        redirectAttributes.addFlashAttribute("success", "Vehicle removed.");
        return "redirect:/vehicles";
    }

    @PostMapping("/{id}/documents")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String upsertDocument(@PathVariable Long id, @Valid @ModelAttribute("documentForm") VehicleDocumentForm form,
                                 BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please provide a valid document type and expiry date.");
            return "redirect:/vehicles/" + id;
        }
        try {
            vehicleService.upsertDocument(id, form);
            redirectAttributes.addFlashAttribute("success", "Document saved.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/vehicles/" + id;
    }

    @PostMapping("/{id}/maintenance")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String addMaintenance(@PathVariable Long id, @Valid @ModelAttribute("maintenanceForm") MaintenanceLogForm form,
                                  BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please provide valid maintenance details.");
            return "redirect:/vehicles/" + id;
        }
        vehicleService.addMaintenanceLog(id, form);
        redirectAttributes.addFlashAttribute("success", "Maintenance entry added.");
        return "redirect:/vehicles/" + id;
    }

    private void validateUniqueRegistration(VehicleForm form, BindingResult bindingResult) {
        validateUniqueRegistration(form, bindingResult, null);
    }

    private void validateUniqueRegistration(VehicleForm form, BindingResult bindingResult, Long excludeId) {
        if (form.getRegistrationNumber() != null
                && vehicleService.isRegistrationNumberTaken(form.getRegistrationNumber().toUpperCase(), excludeId)) {
            bindingResult.addError(new FieldError("form", "registrationNumber",
                    "A vehicle with this registration number already exists"));
        }
    }
}
