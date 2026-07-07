package com.logistics.app.salary.service;

import com.logistics.app.salary.entity.DriverSalarySettlement;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.Month;

@Service
public class SettlementPdfService {

    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 16, Font.BOLD);
    private static final Font HEADING_FONT = new Font(Font.HELVETICA, 11, Font.BOLD);
    private static final Font NORMAL_FONT = new Font(Font.HELVETICA, 10, Font.NORMAL);

    public byte[] generate(DriverSalarySettlement settlement) {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("Driver Salary Settlement", TITLE_FONT));
            document.add(new Paragraph(" "));

            PdfPTable meta = new PdfPTable(2);
            meta.setWidthPercentage(100);
            addRow(meta, "Driver", settlement.getDriver().getName());
            addRow(meta, "Period", Month.of(settlement.getPeriodMonth()) + " " + settlement.getPeriodYear());
            addRow(meta, "Status", settlement.getStatus().toString());
            if (settlement.getPaidDate() != null) {
                addRow(meta, "Paid On", settlement.getPaidDate().toString() + " via " + settlement.getPaymentMode());
            }
            document.add(meta);
            document.add(new Paragraph(" "));

            PdfPTable amounts = new PdfPTable(2);
            amounts.setWidthPercentage(70);
            addRow(amounts, "Base Pay", format(settlement.getBaseAmount()));
            addRow(amounts, "Driver Bhatta", format(settlement.getBhattaAmount()));
            addRow(amounts, "Advances Deducted", "-" + format(settlement.getAdvancesDeducted()));
            addRow(amounts, "Other Deductions", "-" + format(settlement.getOtherDeductions()));
            addRow(amounts, "Net Payable", format(settlement.getNetPayable()));
            document.add(amounts);

            document.close();
            return out.toByteArray();
        } catch (com.lowagie.text.DocumentException e) {
            throw new UncheckedIOException(new IOException("Failed to generate settlement PDF", e));
        }
    }

    private String format(BigDecimal amount) {
        return amount.setScale(2, java.math.RoundingMode.HALF_UP).toString();
    }

    private void addRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, HEADING_FONT));
        labelCell.setBorder(0);
        PdfPCell valueCell = new PdfPCell(new Phrase(value, NORMAL_FONT));
        valueCell.setBorder(0);
        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}
