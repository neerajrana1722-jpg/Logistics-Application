package com.logistics.app.salary.service;

import com.logistics.app.salary.entity.DriverSalarySettlement;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Month;
import java.util.List;

@Service
public class SettlementExcelService {

    private static final String[] HEADERS = {
            "Driver", "Period", "Base Pay", "Bhatta", "Advances Deducted", "Other Deductions", "Net Payable", "Status", "Paid Date", "Payment Mode"
    };

    public byte[] export(List<DriverSalarySettlement> settlements) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Salary Settlements");

            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(boldFont);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (DriverSalarySettlement settlement : settlements) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(settlement.getDriver().getName());
                row.createCell(1).setCellValue(Month.of(settlement.getPeriodMonth()) + " " + settlement.getPeriodYear());
                row.createCell(2).setCellValue(settlement.getBaseAmount().doubleValue());
                row.createCell(3).setCellValue(settlement.getBhattaAmount().doubleValue());
                row.createCell(4).setCellValue(settlement.getAdvancesDeducted().doubleValue());
                row.createCell(5).setCellValue(settlement.getOtherDeductions().doubleValue());
                row.createCell(6).setCellValue(settlement.getNetPayable().doubleValue());
                row.createCell(7).setCellValue(settlement.getStatus().toString());
                row.createCell(8).setCellValue(settlement.getPaidDate() == null ? "" : settlement.getPaidDate().toString());
                row.createCell(9).setCellValue(settlement.getPaymentMode() == null ? "" : settlement.getPaymentMode().toString());
            }

            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to generate settlement Excel export", e);
        }
    }
}
