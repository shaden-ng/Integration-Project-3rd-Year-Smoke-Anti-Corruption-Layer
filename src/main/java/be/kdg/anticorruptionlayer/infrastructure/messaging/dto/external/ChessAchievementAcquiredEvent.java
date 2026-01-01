package be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external;

import java.util.UUID;

public record ChessAchievementAcquiredEvent(
        UUID gameId,
        UUID playerId,
        String playerName,
        String achievementType,
        String achievementDescription,
        String messageType,
        String timestamp
) {
}
