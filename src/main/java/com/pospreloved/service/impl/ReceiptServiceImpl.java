package com.pospreloved.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.pospreloved.entity.TransactionDetail;
import com.pospreloved.entity.TransactionHeader;
import com.pospreloved.service.ReceiptService;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.stream.Stream;

@Service
public class ReceiptServiceImpl implements ReceiptService {

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font FOOTER_FONT = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8);

    @Override
    public File generateReceipt(TransactionHeader transaction) throws IOException {
        File tempFile = File.createTempFile("receipt-" + transaction.getInvoiceNumber(), ".pdf");

        Document document = new Document(PageSize.A7.rotate());
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            addMetadata(document, transaction);
            addContent(document, transaction);

        } catch (DocumentException e) {
            throw new IOException("Error generating PDF", e);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        return tempFile;
    }

    private void addMetadata(Document document, TransactionHeader transaction) {
        document.addTitle("Receipt " + transaction.getInvoiceNumber());
        document.addSubject("Transaction Receipt");
        document.addKeywords("POS, Preloved, Receipt");
        document.addAuthor("POS Preloved Fashion");
        document.addCreator("POS Preloved Fashion");
    }

    private void addContent(Document document, TransactionHeader transaction) throws DocumentException {
        // Title
        Paragraph title = new Paragraph("Struk Belanja", TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(Chunk.NEWLINE);

        // Transaction Info
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        document.add(new Paragraph("Invoice: " + transaction.getInvoiceNumber(), BODY_FONT));
        document.add(new Paragraph("Tanggal: " + transaction.getDateTime().format(formatter), BODY_FONT));
        document.add(new Paragraph("Kasir: " + transaction.getUser().getName(), BODY_FONT));
        document.add(Chunk.NEWLINE);

        // Items Table
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{4, 2, 2, 2});

        addTableHeader(table);
        addTableRows(table, transaction);
        document.add(table);
        document.add(Chunk.NEWLINE);

        // Totals
        addTotals(document, transaction);

        // Footer
        Paragraph footer = new Paragraph("Terima kasih telah berbelanja!", FOOTER_FONT);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);
    }

    private void addTableHeader(PdfPTable table) {
        Stream.of("Item", "Harga", "Qty", "Subtotal").forEach(headerTitle -> {
            PdfPCell header = new PdfPCell();
            header.setBackgroundColor(Color.LIGHT_GRAY);
            header.setBorderWidth(1);
            header.setPhrase(new Phrase(headerTitle, HEADER_FONT));
            header.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(header);
        });
    }

    @SuppressWarnings("deprecation")
    private void addTableRows(PdfPTable table, TransactionHeader transaction) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        for (TransactionDetail detail : transaction.getDetails()) {
            table.addCell(new Phrase(detail.getItem().getName(), BODY_FONT));
            table.addCell(new Phrase(currencyFormat.format(detail.getPrice()), BODY_FONT));
            table.addCell(new Phrase(String.valueOf(detail.getQty()), BODY_FONT));
            table.addCell(new Phrase(currencyFormat.format(detail.getSubtotal()), BODY_FONT));
        }
    }

    @SuppressWarnings("deprecation")
    private void addTotals(Document document, TransactionHeader transaction) throws DocumentException {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        document.add(new Paragraph("Total: " + currencyFormat.format(transaction.getTotal()), HEADER_FONT));
        document.add(new Paragraph("Bayar: " + currencyFormat.format(transaction.getPayment()), BODY_FONT));
        document.add(new Paragraph("Kembali: " + currencyFormat.format(transaction.getChangeAmount()), BODY_FONT));
        document.add(Chunk.NEWLINE);
    }
}
