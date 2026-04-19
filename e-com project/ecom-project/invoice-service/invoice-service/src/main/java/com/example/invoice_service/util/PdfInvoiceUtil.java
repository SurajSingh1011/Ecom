package com.example.invoice_service.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

public class PdfInvoiceUtil {


    public static File generateInvoicePdf(
            String invoiceId,
            String orderId,
            String userId,
            Double amount
    ) throws IOException {

        PDDocument document = new PDDocument();
        PDPage page = new PDPage();
        document.addPage(page);

        PDPageContentStream contentStream =
                new PDPageContentStream(document, page);

        PDType0Font font = PDType0Font.load(
                document,
                PdfInvoiceUtil.class.getResourceAsStream("/fonts/NotoSans-Regular.ttf")
        );

        contentStream.setFont(font, 16);
        contentStream.beginText();
        contentStream.newLineAtOffset(50, 750);
        contentStream.showText("INVOICE");
        contentStream.endText();

        contentStream.setFont(font, 12);
        contentStream.beginText();
        contentStream.newLineAtOffset(50, 700);     // line break move cursor to new line
        contentStream.showText("Invoice ID: " + invoiceId);
        contentStream.newLineAtOffset(0, -20);
        contentStream.showText("Order ID: " + orderId);
        contentStream.newLineAtOffset(0, -20);
        contentStream.showText("User ID: " + userId);
        contentStream.newLineAtOffset(0, -20);
        contentStream.showText("Amount: ₹" + amount);
        contentStream.newLineAtOffset(0, -20);
        contentStream.showText("Date: " + LocalDate.now());
        contentStream.endText();

        contentStream.close();

        File file = new File("invoices/invoice-" + invoiceId + ".pdf");
        file.getParentFile().mkdirs();

        document.save(file);
        document.close();

        return file;
    }
}

