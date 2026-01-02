package be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external;

import java.util.UUID;

public record ChessGameCreatedEvent(
        UUID gameId,
        String whitePlayer,
        String blackPlayer,
        String currentFen,
        String status,
        String messageType,
        String timestamp
) {
}
