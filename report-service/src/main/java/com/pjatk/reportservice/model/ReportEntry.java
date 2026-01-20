package com.pjatk.reportservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "report_history")
public class ReportEntry {
    @Id
    private String id;
    private String exchangeId;
    private String initiatorId;
    private String offeredItemId;
    private String requestedItemId;
    private LocalDateTime eventDate;
    private String pdfPath; // Ścieżka do wygenerowanego pliku
}
