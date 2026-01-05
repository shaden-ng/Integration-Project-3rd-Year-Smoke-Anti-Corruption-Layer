package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external;

import java.util.UUID;

public record ChessGameCreatedEvent(
        UUID gameId,
        String whitePlayer,
        UUID whitePlayerId,
        String blackPlayer,
        UUID blackPlayerId,
        String currentFen,
        String status,
        String messageType,
        String timestamp
) {
}
