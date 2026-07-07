package com.logistics.app.web.controller;

import com.logistics.app.driver.entity.Driver;
import com.logistics.app.driver.service.DriverService;
import com.logistics.app.invoice.entity.Invoice;
import com.logistics.app.invoice.service.InvoiceService;
import com.logistics.app.trip.entity.Trip;
import com.logistics.app.trip.entity.TripStatus;
import com.logistics.app.trip.service.TripService;
import com.logistics.app.vehicle.entity.Vehicle;
import com.logistics.app.vehicle.entity.VehicleDocument;
import com.logistics.app.vehicle.entity.VehicleStatus;
import com.logistics.app.vehicle.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private static final int EXPIRY_ALERT_WINDOW_DAYS = 30;

    private final VehicleService vehicleService;
    private final DriverService driverService;
    private final TripService tripService;
    private final InvoiceService invoiceService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        List<Vehicle> vehicles = vehicleService.findAll();

        long vehiclesOnTrip = vehicles.stream().filter(v -> v.getStatus() == VehicleStatus.ON_TRIP).count();
        long vehiclesAvailable = vehicles.stream().filter(v -> v.getStatus() == VehicleStatus.AVAILABLE).count();

        List<VehicleDocument> expiringDocuments = vehicleService.findDocumentsExpiringWithin(EXPIRY_ALERT_WINDOW_DAYS);
        List<Driver> expiringLicenses = driverService.findLicensesExpiringWithin(EXPIRY_ALERT_WINDOW_DAYS);

        long tripsToday = tripService.findByDate(LocalDate.now()).size();
        long pendingPods = tripService.findAll().stream()
                .filter(t -> t.getStatus() == TripStatus.DELIVERED)
                .count();

        List<Invoice> invoices = invoiceService.findAll();
        BigDecimal outstandingReceivables = invoices.stream()
                .map(invoiceService::getOutstanding)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("vehiclesOnTrip", vehiclesOnTrip);
        model.addAttribute("vehiclesAvailable", vehiclesAvailable);
        model.addAttribute("tripsToday", tripsToday);
        model.addAttribute("pendingPods", pendingPods);
        model.addAttribute("outstandingReceivables", outstandingReceivables);
        model.addAttribute("expiringDocuments", expiringDocuments);
        model.addAttribute("expiringLicenses", expiringLicenses);

        return "dashboard/index";
    }
}
