package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform;

import java.time.LocalDateTime;
import java.util.UUID;

public record MoveMadeEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID catalogGameId,
        UUID gameSessionId,
        UUID playerId,
        String fromSquare,
        String toSquare,
        String sanNotation,
        Integer moveNumber
) {
}
