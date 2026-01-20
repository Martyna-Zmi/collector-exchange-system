package com.pjatk.reportservice.service;

import com.pjatk.reportservice.model.ReportEntry;
import com.pjatk.reportservice.repository.ReportEntryRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelGeneratorService {

    private final ReportEntryRepository repository;

    public ByteArrayInputStream generateHistoryReport() throws IOException {
        List<ReportEntry> history = repository.findAll();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Historia Wymian");

            // Nagłówki
            Row headerRow = sheet.createRow(0);
            String[] columns = {"ID", "ID Wymiany", "Data", "Inicjator", "Przedmiot A", "Przedmiot B"};

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            // Dane
            int rowIdx = 1;
            for (ReportEntry entry : history) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(entry.getId());
                row.createCell(1).setCellValue(entry.getExchangeId());
                row.createCell(2).setCellValue(entry.getEventDate().toString());
                row.createCell(3).setCellValue(entry.getInitiatorId());
                row.createCell(4).setCellValue(entry.getOfferedItemId());
                row.createCell(5).setCellValue(entry.getRequestedItemId());
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}