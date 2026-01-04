package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external;

import java.util.UUID;

public record AchievementAcquiredEvent(
        UUID gameId,
        UUID playerId,
        String playerName,
        String achievementType,
        String achievementDescription,
        String messageType,
        String timestamp
) {
}
