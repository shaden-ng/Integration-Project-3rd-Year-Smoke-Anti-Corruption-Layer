package be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external;

import java.util.UUID;

public record ChessMoveMadeEvent(
        UUID gameId,
        String fromSquare,
        String toSquare,
        String sanNotation,
        String fenAfterMove,
        String player,
        Integer moveNumber,
        String whitePlayer,
        String blackPlayer,
        String moveTime,
        String messageType,
        String timestamp
) {
}
