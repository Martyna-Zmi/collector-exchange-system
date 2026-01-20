package com.pjatk.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeFinalizedEvent {
    private String exchangeId;
    private String initiatorId;
    private String offeredItemId;
    private String requestedItemId;
    private LocalDateTime finalizedAt;
}