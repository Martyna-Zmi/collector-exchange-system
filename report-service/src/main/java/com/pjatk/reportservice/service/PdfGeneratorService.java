package com.pjatk.reportservice.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.pjatk.reportservice.dto.ExchangeFinalizedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.util.UUID;

@Service
public class PdfGeneratorService {

    @Value("${report.storage.path}")
    private String storagePath;

    public String generateConfirmationPdf(ExchangeFinalizedEvent event) {
        // Upewnij się, że katalog istnieje
        File directory = new File(storagePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String filename = "exchange_" + event.getExchangeId() + "_" + UUID.randomUUID().toString().substring(0, 8) + ".pdf";
        String fullPath = storagePath + File.separator + filename;

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(fullPath));

            document.open();

            // Prosty dokument
            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            document.add(new Paragraph("Potwierdzenie Wymiany", titleFont));
            document.add(new Paragraph(" ")); // odstęp

            document.add(new Paragraph("ID Wymiany: " + event.getExchangeId()));
            document.add(new Paragraph("Data: " + event.getFinalizedAt()));
            document.add(new Paragraph("------------------------------------------------"));
            document.add(new Paragraph("Inicjator: " + event.getInitiatorId()));
            document.add(new Paragraph("Przedmiot Oferowany: " + event.getOfferedItemId()));
            document.add(new Paragraph("Przedmiot Otrzymany: " + event.getRequestedItemId()));

            document.close();

            System.out.println("PDF wygenerowany: " + fullPath);
            return fullPath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
