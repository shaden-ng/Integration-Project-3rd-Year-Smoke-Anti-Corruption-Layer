package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external;

import java.util.UUID;

public record ChessGameEndedEvent(
        UUID gameId,
        String whitePlayer,
        String blackPlayer,
        String finalFen,
        String endReason,
        String winner,
        int totalMoves,
        String messageType,
        String timestamp
) {
}
