package com.logistics.app.report.web;

import com.logistics.app.report.dto.CustomerAgingRow;
import com.logistics.app.report.dto.DieselConsumptionRow;
import com.logistics.app.report.dto.DriverEarningsRow;
import com.logistics.app.report.dto.TripProfitabilityRow;
import com.logistics.app.report.dto.VehiclePnlRow;
import com.logistics.app.report.service.ReportExcelService;
import com.logistics.app.report.service.ReportPdfService;
import com.logistics.app.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
public class ReportController {

    private final ReportService reportService;
    private final ReportExcelService reportExcelService;
    private final ReportPdfService reportPdfService;

    @GetMapping
    public String index() {
        return "report/index";
    }

    private LocalDate resolveStart(LocalDate start) {
        return start != null ? start : LocalDate.now().withDayOfMonth(1);
    }

    private LocalDate resolveEnd(LocalDate end) {
        return end != null ? end : LocalDate.now();
    }

    // ---- Trip Profitability ----

    @GetMapping("/trip-profitability")
    public String tripProfitability(@RequestParam(required = false) LocalDate start,
                                     @RequestParam(required = false) LocalDate end, Model model) {
        LocalDate s = resolveStart(start);
        LocalDate e = resolveEnd(end);
        model.addAttribute("start", s);
        model.addAttribute("end", e);
        model.addAttribute("rows", reportService.tripProfitability(s, e));
        return "report/trip-profitability";
    }

    @GetMapping("/trip-profitability/export/excel")
    @ResponseBody
    public ResponseEntity<byte[]> tripProfitabilityExcel(@RequestParam(required = false) LocalDate start,
                                                          @RequestParam(required = false) LocalDate end) {
        List<TripProfitabilityRow> data = reportService.tripProfitability(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("LR No.", "Trip Date", "Vehicle", "Driver", "Freight", "Expenses", "Driver Cost Alloc.", "P&L");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.lrNumber(), r.tripDate().toString(), r.vehicleRegistration(), r.driverName(),
                r.freightAmount().toString(), r.totalExpenses().toString(), r.driverCostAllocation().toString(), r.pnl().toString()
        )).toList();
        return excelResponse("trip-profitability", "Trip Profitability", headers, rows);
    }

    @GetMapping("/trip-profitability/export/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> tripProfitabilityPdf(@RequestParam(required = false) LocalDate start,
                                                        @RequestParam(required = false) LocalDate end) {
        List<TripProfitabilityRow> data = reportService.tripProfitability(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("LR No.", "Trip Date", "Vehicle", "Driver", "Freight", "Expenses", "Driver Cost Alloc.", "P&L");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.lrNumber(), r.tripDate().toString(), r.vehicleRegistration(), r.driverName(),
                r.freightAmount().toString(), r.totalExpenses().toString(), r.driverCostAllocation().toString(), r.pnl().toString()
        )).toList();
        return pdfResponse("trip-profitability", "Trip Profitability Report", headers, rows);
    }

    // ---- Vehicle-wise P&L ----

    @GetMapping("/vehicle-pnl")
    public String vehiclePnl(@RequestParam(required = false) LocalDate start,
                              @RequestParam(required = false) LocalDate end, Model model) {
        LocalDate s = resolveStart(start);
        LocalDate e = resolveEnd(end);
        model.addAttribute("start", s);
        model.addAttribute("end", e);
        model.addAttribute("rows", reportService.vehiclePnl(s, e));
        return "report/vehicle-pnl";
    }

    @GetMapping("/vehicle-pnl/export/excel")
    @ResponseBody
    public ResponseEntity<byte[]> vehiclePnlExcel(@RequestParam(required = false) LocalDate start,
                                                   @RequestParam(required = false) LocalDate end) {
        List<VehiclePnlRow> data = reportService.vehiclePnl(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("Vehicle", "Trips", "Total Freight", "Total Expenses", "Total P&L");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.registrationNumber(), String.valueOf(r.tripCount()), r.totalFreight().toString(),
                r.totalExpenses().toString(), r.totalPnl().toString()
        )).toList();
        return excelResponse("vehicle-pnl", "Vehicle P&L", headers, rows);
    }

    @GetMapping("/vehicle-pnl/export/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> vehiclePnlPdf(@RequestParam(required = false) LocalDate start,
                                                 @RequestParam(required = false) LocalDate end) {
        List<VehiclePnlRow> data = reportService.vehiclePnl(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("Vehicle", "Trips", "Total Freight", "Total Expenses", "Total P&L");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.registrationNumber(), String.valueOf(r.tripCount()), r.totalFreight().toString(),
                r.totalExpenses().toString(), r.totalPnl().toString()
        )).toList();
        return pdfResponse("vehicle-pnl", "Vehicle-wise Monthly P&L", headers, rows);
    }

    // ---- Customer Outstanding Aging ----

    @GetMapping("/customer-aging")
    public String customerAging(@RequestParam(required = false) LocalDate start,
                                 @RequestParam(required = false) LocalDate end, Model model) {
        LocalDate s = resolveStart(start);
        LocalDate e = resolveEnd(end);
        model.addAttribute("start", s);
        model.addAttribute("end", e);
        model.addAttribute("rows", reportService.customerAging(s, e));
        return "report/customer-aging";
    }

    @GetMapping("/customer-aging/export/excel")
    @ResponseBody
    public ResponseEntity<byte[]> customerAgingExcel(@RequestParam(required = false) LocalDate start,
                                                      @RequestParam(required = false) LocalDate end) {
        List<CustomerAgingRow> data = reportService.customerAging(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("Customer", "Current", "1-30 Days", "31-60 Days", "61+ Days", "Total Outstanding");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.customerName(), r.current().toString(), r.days1to30().toString(),
                r.days31to60().toString(), r.days61Plus().toString(), r.totalOutstanding().toString()
        )).toList();
        return excelResponse("customer-aging", "Customer Outstanding Aging", headers, rows);
    }

    @GetMapping("/customer-aging/export/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> customerAgingPdf(@RequestParam(required = false) LocalDate start,
                                                    @RequestParam(required = false) LocalDate end) {
        List<CustomerAgingRow> data = reportService.customerAging(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("Customer", "Current", "1-30 Days", "31-60 Days", "61+ Days", "Total Outstanding");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.customerName(), r.current().toString(), r.days1to30().toString(),
                r.days31to60().toString(), r.days61Plus().toString(), r.totalOutstanding().toString()
        )).toList();
        return pdfResponse("customer-aging", "Customer Outstanding Aging (30/60/90)", headers, rows);
    }

    // ---- Diesel Consumption ----

    @GetMapping("/diesel-consumption")
    public String dieselConsumption(@RequestParam(required = false) LocalDate start,
                                     @RequestParam(required = false) LocalDate end, Model model) {
        LocalDate s = resolveStart(start);
        LocalDate e = resolveEnd(end);
        model.addAttribute("start", s);
        model.addAttribute("end", e);
        model.addAttribute("rows", reportService.dieselConsumption(s, e));
        return "report/diesel-consumption";
    }

    @GetMapping("/diesel-consumption/export/excel")
    @ResponseBody
    public ResponseEntity<byte[]> dieselConsumptionExcel(@RequestParam(required = false) LocalDate start,
                                                          @RequestParam(required = false) LocalDate end) {
        List<DieselConsumptionRow> data = reportService.dieselConsumption(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("Vehicle", "Total Litres", "Total Distance (km)", "Km/Litre");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.registrationNumber(), r.totalLitres().toString(), r.totalDistanceKm().toString(), r.kmPerLitre().toString()
        )).toList();
        return excelResponse("diesel-consumption", "Diesel Consumption", headers, rows);
    }

    @GetMapping("/diesel-consumption/export/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> dieselConsumptionPdf(@RequestParam(required = false) LocalDate start,
                                                        @RequestParam(required = false) LocalDate end) {
        List<DieselConsumptionRow> data = reportService.dieselConsumption(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("Vehicle", "Total Litres", "Total Distance (km)", "Km/Litre");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.registrationNumber(), r.totalLitres().toString(), r.totalDistanceKm().toString(), r.kmPerLitre().toString()
        )).toList();
        return pdfResponse("diesel-consumption", "Diesel Consumption per Vehicle (km/litre)", headers, rows);
    }

    // ---- Driver-wise Trips & Earnings ----

    @GetMapping("/driver-earnings")
    public String driverEarnings(@RequestParam(required = false) LocalDate start,
                                  @RequestParam(required = false) LocalDate end, Model model) {
        LocalDate s = resolveStart(start);
        LocalDate e = resolveEnd(end);
        model.addAttribute("start", s);
        model.addAttribute("end", e);
        model.addAttribute("rows", reportService.driverEarnings(s, e));
        return "report/driver-earnings";
    }

    @GetMapping("/driver-earnings/export/excel")
    @ResponseBody
    public ResponseEntity<byte[]> driverEarningsExcel(@RequestParam(required = false) LocalDate start,
                                                       @RequestParam(required = false) LocalDate end) {
        List<DriverEarningsRow> data = reportService.driverEarnings(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("Driver", "Trips", "Total Freight Earnings");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.driverName(), String.valueOf(r.tripCount()), r.totalFreight().toString()
        )).toList();
        return excelResponse("driver-earnings", "Driver Earnings", headers, rows);
    }

    @GetMapping("/driver-earnings/export/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> driverEarningsPdf(@RequestParam(required = false) LocalDate start,
                                                     @RequestParam(required = false) LocalDate end) {
        List<DriverEarningsRow> data = reportService.driverEarnings(resolveStart(start), resolveEnd(end));
        List<String> headers = List.of("Driver", "Trips", "Total Freight Earnings");
        List<List<String>> rows = data.stream().map(r -> List.of(
                r.driverName(), String.valueOf(r.tripCount()), r.totalFreight().toString()
        )).toList();
        return pdfResponse("driver-earnings", "Driver-wise Trips & Earnings", headers, rows);
    }

    private ResponseEntity<byte[]> excelResponse(String filename, String sheetName, List<String> headers, List<List<String>> rows) {
        byte[] excel = reportExcelService.export(sheetName, headers, rows);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + ".xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excel);
    }

    private ResponseEntity<byte[]> pdfResponse(String filename, String title, List<String> headers, List<List<String>> rows) {
        byte[] pdf = reportPdfService.export(title, headers, rows);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
