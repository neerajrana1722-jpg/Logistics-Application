package com.logistics.app.trip.web;

import com.logistics.app.customer.service.CustomerService;
import com.logistics.app.driver.service.DriverService;
import com.logistics.app.trip.dto.CheckpointForm;
import com.logistics.app.trip.dto.ExpenseForm;
import com.logistics.app.trip.dto.TripForm;
import com.logistics.app.trip.entity.Trip;
import com.logistics.app.trip.entity.TripExpenseType;
import com.logistics.app.trip.service.TripService;
import com.logistics.app.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/trips")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
public class TripController {

    private final TripService tripService;
    private final VehicleService vehicleService;
    private final DriverService driverService;
    private final CustomerService customerService;

    @ModelAttribute
    public void addReferenceData(Model model) {
        model.addAttribute("expenseTypes", TripExpenseType.values());
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("trips", tripService.findAll());
        return "trip/list";
    }

    @GetMapping("/register")
    public String dailyRegister(@RequestParam(required = false) String date, Model model) {
        LocalDate selectedDate = (date == null || date.isBlank()) ? LocalDate.now() : LocalDate.parse(date);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("trips", tripService.findByDate(selectedDate));
        return "trip/register";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String newForm(Model model) {
        model.addAttribute("form", new TripForm());
        addFormReferenceData(model);
        return "trip/form";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String create(@Valid @ModelAttribute("form") TripForm form, BindingResult bindingResult,
                          Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            addFormReferenceData(model);
            return "trip/form";
        }
        try {
            Trip trip = tripService.create(form);
            redirectAttributes.addFlashAttribute("success", "Trip " + trip.getLrNumber() + " created.");
            return "redirect:/trips/" + trip.getId();
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            addFormReferenceData(model);
            return "trip/form";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Trip trip = tripService.getOrThrow(id);
        model.addAttribute("trip", trip);
        model.addAttribute("checkpoints", tripService.getCheckpoints(id));
        model.addAttribute("expenses", tripService.getExpenses(id));
        model.addAttribute("pnl", tripService.calculatePnl(trip));
        model.addAttribute("checkpointForm", new CheckpointForm());
        model.addAttribute("expenseForm", new ExpenseForm());
        return "trip/view";
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String start(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return transition(id, redirectAttributes, () -> tripService.transitionToInTransit(id), "Trip marked In Transit.");
    }

    @PostMapping("/{id}/deliver")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String deliver(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return transition(id, redirectAttributes, () -> tripService.transitionToDelivered(id), "Trip marked Delivered.");
    }

    @PostMapping("/{id}/pod")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String receivePod(@PathVariable Long id, @RequestParam MultipartFile podFile,
                              RedirectAttributes redirectAttributes) {
        return transition(id, redirectAttributes, () -> tripService.receivePod(id, podFile), "POD received.");
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String close(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return transition(id, redirectAttributes, () -> tripService.closeTrip(id), "Trip closed.");
    }

    @PostMapping("/{id}/checkpoints")
    public String addCheckpoint(@PathVariable Long id, @Valid @ModelAttribute("checkpointForm") CheckpointForm form,
                                 BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please provide a valid location and time.");
            return "redirect:/trips/" + id;
        }
        tripService.addCheckpoint(id, form);
        redirectAttributes.addFlashAttribute("success", "Checkpoint added.");
        return "redirect:/trips/" + id;
    }

    @PostMapping("/{id}/expenses")
    public String addExpense(@PathVariable Long id, @Valid @ModelAttribute("expenseForm") ExpenseForm form,
                              BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please provide a valid expense type, date, and amount.");
            return "redirect:/trips/" + id;
        }
        tripService.addExpense(id, form);
        redirectAttributes.addFlashAttribute("success", "Expense added.");
        return "redirect:/trips/" + id;
    }

    private String transition(Long id, RedirectAttributes redirectAttributes, Runnable action, String successMessage) {
        try {
            action.run();
            redirectAttributes.addFlashAttribute("success", successMessage);
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/trips/" + id;
    }

    private void addFormReferenceData(Model model) {
        model.addAttribute("vehicles", vehicleService.findAll());
        model.addAttribute("drivers", driverService.findAll());
        model.addAttribute("customers", customerService.findAll());
    }
}
