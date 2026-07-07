package com.logistics.app.invoice.service;

import com.logistics.app.invoice.entity.Invoice;
import com.logistics.app.invoice.entity.InvoiceLineItem;
import com.logistics.app.settings.entity.CompanySettings;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class InvoicePdfService {

    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 18, Font.BOLD);
    private static final Font HEADING_FONT = new Font(Font.HELVETICA, 11, Font.BOLD);
    private static final Font NORMAL_FONT = new Font(Font.HELVETICA, 10, Font.NORMAL);
    private static final Font SMALL_FONT = new Font(Font.HELVETICA, 8, Font.NORMAL);

    public byte[] generate(Invoice invoice, List<InvoiceLineItem> lineItems, CompanySettings company) {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph(company.getCompanyName(), TITLE_FONT));
            if (company.getAddress() != null) {
                document.add(new Paragraph(company.getAddress(), NORMAL_FONT));
            }
            if (company.getGstin() != null) {
                document.add(new Paragraph("GSTIN: " + company.getGstin(), NORMAL_FONT));
            }
            document.add(new Paragraph(" "));

            document.add(new Paragraph("TAX INVOICE", HEADING_FONT));
            document.add(blankLine());

            PdfPTable metaTable = new PdfPTable(2);
            metaTable.setWidthPercentage(100);
            addMetaRow(metaTable, "Invoice No.", invoice.getInvoiceNumber());
            addMetaRow(metaTable, "Invoice Date", invoice.getInvoiceDate().toString());
            addMetaRow(metaTable, "Due Date", invoice.getDueDate().toString());
            addMetaRow(metaTable, "Bill To", invoice.getCustomer().getName());
            addMetaRow(metaTable, "Customer GSTIN", invoice.getCustomer().getGstin() == null ? "-" : invoice.getCustomer().getGstin());
            addMetaRow(metaTable, "Place of Supply",
                    invoice.getPlaceOfSupply() == null ? "-" : invoice.getPlaceOfSupply().getStateName());
            document.add(metaTable);
            document.add(blankLine());

            PdfPTable itemsTable = new PdfPTable(new float[]{2.5f, 3f, 1.5f, 1.5f, 1.5f});
            itemsTable.setWidthPercentage(100);
            addHeaderCell(itemsTable, "LR No.");
            addHeaderCell(itemsTable, "Route");
            addHeaderCell(itemsTable, "Weight (t)");
            addHeaderCell(itemsTable, "Rate");
            addHeaderCell(itemsTable, "Amount");

            for (InvoiceLineItem item : lineItems) {
                addBodyCell(itemsTable, item.getLrNumber());
                addBodyCell(itemsTable, item.getRoute());
                addBodyCell(itemsTable, item.getWeightTons() == null ? "-" : item.getWeightTons().toString());
                addBodyCell(itemsTable, item.getRateAmount().toString());
                addBodyCell(itemsTable, item.getAmount().toString());
            }
            document.add(itemsTable);
            document.add(blankLine());

            PdfPTable totalsTable = new PdfPTable(2);
            totalsTable.setWidthPercentage(50);
            totalsTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            addMetaRow(totalsTable, "Subtotal", format(invoice.getSubtotalAmount()));
            if (invoice.isRcmApplicable()) {
                addMetaRow(totalsTable, "GST", "Payable under Reverse Charge");
            } else {
                if (invoice.getCgstAmount().signum() > 0) {
                    addMetaRow(totalsTable, "CGST", format(invoice.getCgstAmount()));
                    addMetaRow(totalsTable, "SGST", format(invoice.getSgstAmount()));
                }
                if (invoice.getIgstAmount().signum() > 0) {
                    addMetaRow(totalsTable, "IGST", format(invoice.getIgstAmount()));
                }
            }
            addMetaRow(totalsTable, "Total", format(invoice.getTotalAmount()));
            document.add(totalsTable);

            if (invoice.isRcmApplicable()) {
                document.add(blankLine());
                document.add(new Paragraph(
                        "Tax on this invoice is payable by the recipient under Reverse Charge Mechanism (RCM).",
                        SMALL_FONT));
            }

            document.add(blankLine());
            if (company.getBankName() != null) {
                document.add(new Paragraph("Bank Details", HEADING_FONT));
                document.add(new Paragraph("Bank: " + company.getBankName(), SMALL_FONT));
                if (company.getBankAccountNumber() != null) {
                    document.add(new Paragraph("Account No.: " + company.getBankAccountNumber(), SMALL_FONT));
                }
                if (company.getBankIfsc() != null) {
                    document.add(new Paragraph("IFSC: " + company.getBankIfsc(), SMALL_FONT));
                }
            }

            document.close();
            return out.toByteArray();
        } catch (com.lowagie.text.DocumentException e) {
            throw new UncheckedIOException(new java.io.IOException("Failed to generate invoice PDF", e));
        }
    }

    private Paragraph blankLine() {
        return new Paragraph(" ");
    }

    private String format(BigDecimal amount) {
        return amount.setScale(2, java.math.RoundingMode.HALF_UP).toString();
    }

    private void addMetaRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, HEADING_FONT));
        labelCell.setBorder(0);
        PdfPCell valueCell = new PdfPCell(new Phrase(value, NORMAL_FONT));
        valueCell.setBorder(0);
        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, HEADING_FONT));
        cell.setGrayFill(0.9f);
        table.addCell(cell);
    }

    private void addBodyCell(PdfPTable table, String text) {
        table.addCell(new Phrase(text, NORMAL_FONT));
    }
}
