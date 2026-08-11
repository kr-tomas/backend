package kr.ai.tomas.email.domain;

import java.time.Instant;
import java.util.UUID;

import lombok.Builder;

@Builder
public record EmailDeliveryResult(UUID deliveryId, Instant sentAt) {
}
