package com.logistics.app.report.service;

import com.logistics.app.invoice.entity.Invoice;
import com.logistics.app.invoice.repository.InvoiceRepository;
import com.logistics.app.invoice.service.InvoiceService;
import com.logistics.app.report.dto.CustomerAgingRow;
import com.logistics.app.report.dto.DieselConsumptionRow;
import com.logistics.app.report.dto.DriverEarningsRow;
import com.logistics.app.report.dto.TripProfitabilityRow;
import com.logistics.app.report.dto.VehiclePnlRow;
import com.logistics.app.trip.entity.Trip;
import com.logistics.app.trip.entity.TripExpense;
import com.logistics.app.trip.repository.TripExpenseRepository;
import com.logistics.app.trip.repository.TripRepository;
import com.logistics.app.trip.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final TripRepository tripRepository;
    private final TripExpenseRepository tripExpenseRepository;
    private final TripService tripService;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    public List<TripProfitabilityRow> tripProfitability(LocalDate start, LocalDate end) {
        return tripRepository.findClosedTripsBetween(start, end).stream()
                .map(trip -> {
                    BigDecimal totalExpenses = tripExpenseRepository.sumAmountByTripId(trip.getId());
                    BigDecimal pnl = tripService.calculatePnl(trip);
                    return new TripProfitabilityRow(trip.getLrNumber(), trip.getTripDate(),
                            trip.getVehicle().getRegistrationNumber(), trip.getDriver().getName(),
                            trip.getFreightAmount(), totalExpenses, trip.getDriverCostAllocation(), pnl);
                })
                .toList();
    }

    public List<VehiclePnlRow> vehiclePnl(LocalDate start, LocalDate end) {
        List<Trip> trips = tripRepository.findClosedTripsBetween(start, end);

        Map<String, List<Trip>> byVehicle = trips.stream()
                .collect(java.util.stream.Collectors.groupingBy(t -> t.getVehicle().getRegistrationNumber(), LinkedHashMap::new,
                        java.util.stream.Collectors.toList()));

        List<VehiclePnlRow> rows = new ArrayList<>();
        for (Map.Entry<String, List<Trip>> entry : byVehicle.entrySet()) {
            BigDecimal totalFreight = BigDecimal.ZERO;
            BigDecimal totalExpenses = BigDecimal.ZERO;
            BigDecimal totalPnl = BigDecimal.ZERO;
            for (Trip trip : entry.getValue()) {
                totalFreight = totalFreight.add(trip.getFreightAmount());
                totalExpenses = totalExpenses.add(tripExpenseRepository.sumAmountByTripId(trip.getId()));
                totalPnl = totalPnl.add(tripService.calculatePnl(trip));
            }
            rows.add(new VehiclePnlRow(entry.getKey(), entry.getValue().size(), totalFreight, totalExpenses, totalPnl));
        }
        rows.sort(Comparator.comparing(VehiclePnlRow::registrationNumber));
        return rows;
    }

    public List<DriverEarningsRow> driverEarnings(LocalDate start, LocalDate end) {
        List<Trip> trips = tripRepository.findClosedTripsBetween(start, end);

        Map<String, List<Trip>> byDriver = trips.stream()
                .collect(java.util.stream.Collectors.groupingBy(t -> t.getDriver().getName(), LinkedHashMap::new,
                        java.util.stream.Collectors.toList()));

        List<DriverEarningsRow> rows = new ArrayList<>();
        for (Map.Entry<String, List<Trip>> entry : byDriver.entrySet()) {
            BigDecimal totalFreight = entry.getValue().stream()
                    .map(Trip::getFreightAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            rows.add(new DriverEarningsRow(entry.getKey(), entry.getValue().size(), totalFreight));
        }
        rows.sort(Comparator.comparing(DriverEarningsRow::driverName));
        return rows;
    }

    public List<DieselConsumptionRow> dieselConsumption(LocalDate start, LocalDate end) {
        List<TripExpense> dieselExpenses = tripExpenseRepository.findDieselExpensesBetween(start, end);
        List<Trip> closedTrips = tripRepository.findClosedTripsBetween(start, end);

        Map<String, BigDecimal> litresByVehicle = new LinkedHashMap<>();
        for (TripExpense expense : dieselExpenses) {
            String reg = expense.getTrip().getVehicle().getRegistrationNumber();
            BigDecimal litres = expense.getLitres() == null ? BigDecimal.ZERO : expense.getLitres();
            litresByVehicle.merge(reg, litres, BigDecimal::add);
        }

        Map<String, BigDecimal> kmByVehicle = new LinkedHashMap<>();
        for (Trip trip : closedTrips) {
            String reg = trip.getVehicle().getRegistrationNumber();
            BigDecimal km = trip.getDistanceKm() == null ? BigDecimal.ZERO : trip.getDistanceKm();
            kmByVehicle.merge(reg, km, BigDecimal::add);
        }

        java.util.Set<String> allVehicles = new java.util.TreeSet<>();
        allVehicles.addAll(litresByVehicle.keySet());
        allVehicles.addAll(kmByVehicle.keySet());

        List<DieselConsumptionRow> rows = new ArrayList<>();
        for (String reg : allVehicles) {
            BigDecimal litres = litresByVehicle.getOrDefault(reg, BigDecimal.ZERO);
            BigDecimal km = kmByVehicle.getOrDefault(reg, BigDecimal.ZERO);
            BigDecimal kmPerLitre = litres.signum() > 0
                    ? km.divide(litres, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            rows.add(new DieselConsumptionRow(reg, litres, km, kmPerLitre));
        }
        return rows;
    }

    public List<CustomerAgingRow> customerAging(LocalDate start, LocalDate end) {
        List<Invoice> invoices = invoiceRepository.findByInvoiceDateBetween(start, end);
        LocalDate today = LocalDate.now();

        Map<String, BigDecimal[]> byCustomer = new LinkedHashMap<>();
        for (Invoice invoice : invoices) {
            BigDecimal outstanding = invoiceService.getOutstanding(invoice);
            if (outstanding.signum() <= 0) {
                continue;
            }
            String name = invoice.getCustomer().getName();
            BigDecimal[] buckets = byCustomer.computeIfAbsent(name, k -> new BigDecimal[]{
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});

            long daysPastDue = java.time.temporal.ChronoUnit.DAYS.between(invoice.getDueDate(), today);
            if (daysPastDue <= 0) {
                buckets[0] = buckets[0].add(outstanding);
            } else if (daysPastDue <= 30) {
                buckets[1] = buckets[1].add(outstanding);
            } else if (daysPastDue <= 60) {
                buckets[2] = buckets[2].add(outstanding);
            } else {
                buckets[3] = buckets[3].add(outstanding);
            }
        }

        List<CustomerAgingRow> rows = new ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> entry : byCustomer.entrySet()) {
            BigDecimal[] b = entry.getValue();
            BigDecimal total = b[0].add(b[1]).add(b[2]).add(b[3]);
            rows.add(new CustomerAgingRow(entry.getKey(), b[0], b[1], b[2], b[3], total));
        }
        rows.sort(Comparator.comparing(CustomerAgingRow::customerName));
        return rows;
    }
}
