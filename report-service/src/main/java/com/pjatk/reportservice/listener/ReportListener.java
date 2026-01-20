package com.pjatk.reportservice.listener;

import com.pjatk.reportservice.dto.ExchangeFinalizedEvent;
import com.pjatk.reportservice.model.ReportEntry;
import com.pjatk.reportservice.repository.ReportEntryRepository;
import com.pjatk.reportservice.service.PdfGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReportListener {

    private final PdfGeneratorService pdfGeneratorService;
    private final ReportEntryRepository reportEntryRepository;

    @Configuration
    static class ListenerConfig {
        @Bean
        public MessageConverter jsonMessageConverter() {
            return new Jackson2JsonMessageConverter();
        }
    }

    @RabbitListener(queues = "q.exchange-report")
    public void handleExchangeEvent(ExchangeFinalizedEvent event) {
        log.info("Odebrano zdarzenie wymiany: {}", event.getExchangeId());

        // 1. Generuj PDF
        String pdfPath = pdfGeneratorService.generateConfirmationPdf(event);

        // 2. Zapisz w historii raportowej
        ReportEntry entry = ReportEntry.builder()
                .exchangeId(event.getExchangeId())
                .initiatorId(event.getInitiatorId())
                .offeredItemId(event.getOfferedItemId())
                .requestedItemId(event.getRequestedItemId())
                .eventDate(event.getFinalizedAt())
                .pdfPath(pdfPath)
                .build();

        reportEntryRepository.save(entry);
        log.info("Dane zapisane do bazy raportowej.");
    }
}
