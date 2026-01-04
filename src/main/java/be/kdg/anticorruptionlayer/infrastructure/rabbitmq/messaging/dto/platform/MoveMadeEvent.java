package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform;

import java.time.LocalDateTime;
import java.util.UUID;

public record MoveMadeEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID catalogGameId,
        UUID gameInstanceId,
        UUID playerId,
        int moveNumber,
        String moveData,
        String gameState
) {
}
