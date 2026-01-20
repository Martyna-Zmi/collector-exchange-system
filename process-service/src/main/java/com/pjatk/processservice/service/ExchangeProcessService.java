package com.pjatk.processservice.service;

import com.pjatk.grpc.resource.ItemResponse;
import com.pjatk.processservice.config.RabbitMQConfig;
import com.pjatk.processservice.dto.ExchangeFinalizedEvent;
import com.pjatk.processservice.integration.ResourceClient;
import com.pjatk.processservice.model.Exchange;
import com.pjatk.processservice.repository.ExchangeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeProcessService {

    private final ExchangeRepository exchangeRepository;
    private final ResourceClient resourceClient;
    private final RabbitTemplate rabbitTemplate;

    public Exchange createProposal(String initiatorId, String offeredItemId, String requestedItemId) {
        ItemResponse offered = resourceClient.getItem(offeredItemId);
        ItemResponse requested = resourceClient.getItem(requestedItemId);

        if (offered == null || requested == null) {
            throw new IllegalArgumentException("Jeden z przedmiotów nie istnieje.");
        }
        if (!offered.getIsAvailable() || !requested.getIsAvailable()) {
            throw new IllegalStateException("Jeden z przedmiotów jest już niedostępny.");
        }
        if (!offered.getOwnerId().equals(initiatorId)) {
            throw new IllegalArgumentException("Nie jesteś właścicielem oferowanego przedmiotu.");
        }

        Exchange exchange = Exchange.builder()
                .initiatorId(initiatorId)
                .offeredItemId(offeredItemId)
                .requestedItemId(requestedItemId)
                .status(Exchange.ExchangeStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        return exchangeRepository.save(exchange);
    }

    @Transactional
    public void acceptExchange(String exchangeId) {
        Exchange exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wymiany"));

        if (exchange.getStatus() != Exchange.ExchangeStatus.PENDING) {
            throw new IllegalStateException("Wymiana nie jest w stanie oczekiwania.");
        }

        boolean lockOffered = resourceClient.lockItem(exchange.getOfferedItemId());
        boolean lockRequested = resourceClient.lockItem(exchange.getRequestedItemId());

        if (!lockOffered || !lockRequested) {
            exchange.setStatus(Exchange.ExchangeStatus.FAILED);
            exchangeRepository.save(exchange);
            throw new IllegalStateException("Nie udało się zablokować przedmiotów. Transakcja anulowana.");
        }
        exchange.setStatus(Exchange.ExchangeStatus.ACCEPTED);
        exchangeRepository.save(exchange);

        ExchangeFinalizedEvent event = ExchangeFinalizedEvent.builder()
                .exchangeId(exchange.getId())
                .initiatorId(exchange.getInitiatorId())
                .offeredItemId(exchange.getOfferedItemId())
                .requestedItemId(exchange.getRequestedItemId())
                .finalizedAt(LocalDateTime.now())
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                event
        );

        log.info("Zdarzenie wysłane do kolejki: {}", event);
    }
}