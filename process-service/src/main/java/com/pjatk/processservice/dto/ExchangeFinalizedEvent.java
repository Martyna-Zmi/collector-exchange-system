package com.pjatk.processservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeFinalizedEvent {
    private String exchangeId;
    private String initiatorId;
    private String offeredItemId;
    private String requestedItemId;
    private LocalDateTime finalizedAt;
}
