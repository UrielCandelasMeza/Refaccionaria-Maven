package com.poo.refaccionaria.services;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.poo.refaccionaria.models.SalesModel;
import com.poo.refaccionaria.models.SalesProductsModel;

import java.awt.Color;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TicketPdfService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    public void generate(SalesModel sale, List<SalesProductsModel> details, Path output) throws Exception {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(output.toFile())) {
            PdfWriter.getInstance(document, fos);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(22, 27, 51));
            Font totalFont = new Font(Font.HELVETICA, 12, Font.BOLD, new Color(22, 27, 51));
            Font normal = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(13, 12, 29));
            Font bold = new Font(Font.HELVETICA, 10, Font.BOLD, new Color(13, 12, 29));
            Font whiteBold = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);

            Paragraph title = new Paragraph("Refaccionaria - Ticket de venta", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(12);
            document.add(title);

            document.add(new Paragraph("Folio: " + safe(sale.getId()), normal));
            document.add(new Paragraph("Fecha: " + (sale.getDateTime() == null ? "-" : DATE_FORMAT.format(sale.getDateTime())), normal));
            document.add(new Paragraph("Ubicación: " + (sale.getLocation() == null ? "-" : safe(sale.getLocation().getName())), normal));
            document.add(new Paragraph("Vendedor: " + (sale.getSeller() == null ? "-" : safe(sale.getSeller().getFullName())), normal));
            document.add(new Paragraph("Método de pago: " + safe(sale.getPaymentMethod()), normal));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(new float[]{2.2f, 4f, 1.2f, 1.8f, 1.8f});
            table.setWidthPercentage(100);
            addHeader(table, "SKU", whiteBold);
            addHeader(table, "Producto", whiteBold);
            addHeader(table, "Cant.", whiteBold);
            addHeader(table, "P. Unit.", whiteBold);
            addHeader(table, "Subtotal", whiteBold);

            for (SalesProductsModel d : details) {
                table.addCell(cell(safe(d.getProduct().getProductId()), normal, Element.ALIGN_LEFT));
                table.addCell(cell(safe(d.getProduct().getName()), normal, Element.ALIGN_LEFT));
                table.addCell(cell(String.valueOf(d.getAmount()), normal, Element.ALIGN_CENTER));
                table.addCell(cell(money(d.getUnitPrice()), normal, Element.ALIGN_RIGHT));
                table.addCell(cell(money(d.getSubtotal()), normal, Element.ALIGN_RIGHT));
            }
            document.add(table);
            document.add(Chunk.NEWLINE);

            PdfPTable totals = new PdfPTable(new float[]{3f, 1.5f});
            totals.setWidthPercentage(40);
            totals.setHorizontalAlignment(Element.ALIGN_RIGHT);
            addTotalRow(totals, "Subtotal:", money(sale.getSubtotal()), bold, normal);
            addTotalRow(totals, "IVA:", money(sale.getTax()), bold, normal);
            addTotalRow(totals, "Total:", money(sale.getTotal()), totalFont, totalFont);
            document.add(totals);

            document.close();
        }
    }

    private void addHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(22, 27, 51));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private PdfPCell cell(String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(align);
        return cell;
    }

    private void addTotalRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell l = new PdfPCell(new Phrase(label, labelFont));
        l.setBorder(Rectangle.NO_BORDER);
        l.setPadding(4);
        l.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(l);

        PdfPCell v = new PdfPCell(new Phrase(value, valueFont));
        v.setBorder(Rectangle.NO_BORDER);
        v.setPadding(4);
        v.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(v);
    }

    private String money(BigDecimal value) {
        if (value == null) return "$0.00";
        return "$" + value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String safe(String value) {
        return value == null ? "-" : value;
    }
}
