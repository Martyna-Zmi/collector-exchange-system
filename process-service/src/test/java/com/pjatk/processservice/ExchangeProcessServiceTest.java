package com.pjatk.processervice;

import com.pjatk.grpc.resource.ItemResponse;
import com.pjatk.processservice.config.RabbitMQConfig;
import com.pjatk.processservice.dto.ExchangeFinalizedEvent;
import com.pjatk.processservice.integration.ResourceClient;
import com.pjatk.processservice.model.Exchange;
import com.pjatk.processservice.repository.ExchangeRepository;
import com.pjatk.processservice.service.ExchangeProcessService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Optional;

import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExchangeProcessServiceTest {

    @Mock
    private ExchangeRepository exchangeRepository;
    @Mock
    private ResourceClient resourceClient;
    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ExchangeProcessService service;

    @Test
    void createProposal_ShouldSucceed_WhenItemsAreValid() {
        String initiatorId = "user1";
        String offeredId = "item1";
        String requestedId = "item2";

        when(resourceClient.getItem(offeredId)).thenReturn(ItemResponse.newBuilder()
                .setItemId(offeredId).setOwnerId(initiatorId).setIsAvailable(true).build());
        when(resourceClient.getItem(requestedId)).thenReturn(ItemResponse.newBuilder()
                .setItemId(requestedId).setOwnerId("user2").setIsAvailable(true).build());

        when(exchangeRepository.save(any(Exchange.class))).thenAnswer(invocation -> {
            Exchange ex = invocation.getArgument(0);
            ex.setId("exchange123");
            return ex;
        });

        Exchange result = service.createProposal(initiatorId, offeredId, requestedId);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("exchange123", result.getId());
        Assertions.assertEquals(Exchange.ExchangeStatus.PENDING, result.getStatus());
        verify(exchangeRepository).save(any(Exchange.class));
    }

    @Test
    void acceptExchange_ShouldPublishEvent_WhenSuccessful() {
        String exchangeId = "ex1";
        String userId = "user2";

        Exchange exchange = Exchange.builder()
                .id(exchangeId)
                .initiatorId("user1")
                .offeredItemId("item1")
                .requestedItemId("item2")
                .status(Exchange.ExchangeStatus.PENDING)
                .build();

        when(exchangeRepository.findById(exchangeId)).thenReturn(Optional.of(exchange));
        when(resourceClient.getItem("item2")).thenReturn(ItemResponse.newBuilder()
                .setItemId("item2").setOwnerId("user2").setIsAvailable(true).build());
        when(resourceClient.lockItem("item1")).thenReturn(true);
        when(resourceClient.lockItem("item2")).thenReturn(true);

        service.acceptExchange(exchangeId, userId);

        Assertions.assertEquals(Exchange.ExchangeStatus.ACCEPTED, exchange.getStatus());
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE_NAME),
                eq(RabbitMQConfig.ROUTING_KEY),
                any(ExchangeFinalizedEvent.class)
        );
    }

    @Test
    void createProposal_ShouldThrow_WhenOwnerMismatch() {
        String initiatorId = "thief";
        String offeredId = "item1";

        when(resourceClient.getItem(offeredId)).thenReturn(ItemResponse.newBuilder()
                .setItemId(offeredId).setOwnerId("realOwner").setIsAvailable(true).build());
        when(resourceClient.getItem("item2")).thenReturn(ItemResponse.newBuilder().build());

        assertThrows(IllegalStateException.class, () ->
                service.createProposal(initiatorId, offeredId, "item2")
        );
    }
}