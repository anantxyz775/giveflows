package com.giveflow.service;

import com.giveflow.entity.Donation;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.ZoneId;
import java.util.Locale;

/**
 * Generates the 80G donation receipt PDF for a completed Donation.
 * Rendered on demand (not stored) so the receipt always reflects the
 * latest NGO/donor details at download time.
 */
@Service
public class ReceiptService {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(Locale.forLanguageTag("en-IN"));

    public byte[] generateReceiptPdf(Donation donation) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 50, 50, 60, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, new Color(0, 51, 102));
            Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font smallGrey = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);

            Paragraph title = new Paragraph("GiveFlow — Donation Receipt", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(4);
            document.add(title);

            Paragraph subtitle = new Paragraph("Issued under Section 80G of the Income Tax Act, 1961", smallGrey);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.2f, 2f});

            addRow(table, "Receipt No.", donation.getReceiptNo(), headingFont, bodyFont);
            addRow(table, "Date", donation.getCreatedAt().atZone(ZoneId.systemDefault()).format(DATE_FMT), headingFont, bodyFont);
            addRow(table, "Donor Name", donation.getDonor().getFullName(), headingFont, bodyFont);
            addRow(table, "Donor Email", donation.getDonor().getEmail(), headingFont, bodyFont);
            addRow(table, "PAN", donation.getPanNumber() != null ? donation.getPanNumber() : "Not provided", headingFont, bodyFont);
            addRow(table, "NGO", donation.getNgo().getName(), headingFont, bodyFont);
            addRow(table, "NGO 80G Certificate", donation.getNgo().getSec80gCode() != null ? donation.getNgo().getSec80gCode() : "N/A", headingFont, bodyFont);
            addRow(table, "Amount Donated", "\u20B9" + donation.getAmount().toPlainString(), headingFont, bodyFont);
            addRow(table, "Payment Method", donation.getPaymentMethod() != null ? donation.getPaymentMethod() : "N/A", headingFont, bodyFont);

            table.setSpacingAfter(24);
            document.add(table);

            Paragraph note = new Paragraph(
                    "This receipt confirms a donation made through the GiveFlow platform. "
                    + "Donors may be eligible to claim a tax deduction under Section 80G, subject to "
                    + "applicable limits and the NGO's exemption status. Please retain this receipt for your records.",
                    bodyFont);
            note.setSpacingAfter(16);
            document.add(note);

            Paragraph footer = new Paragraph("This is a system-generated receipt and does not require a signature.", smallGrey);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate receipt PDF for " + donation.getReceiptNo(), e);
        }
    }

    private void addRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.BOTTOM);
        labelCell.setPadding(6);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.BOTTOM);
        valueCell.setPadding(6);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}
