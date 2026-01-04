package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external;

import java.util.UUID;

public record ChessMoveMadeEvent(
        UUID gameId,
        String fromSquare,
        String toSquare,
        String sanNotation,
        String fenAfterMove,
        String player,
        Integer moveNumber,
        String whitePlayerId,
        String whitePlayerName,
        String blackPlayerId,
        String blackPlayerName,
        String moveTime,
        String messageType,
        String timestamp
) {
}
