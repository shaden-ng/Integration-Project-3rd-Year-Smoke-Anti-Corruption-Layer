package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external;

import java.util.List;
import java.util.UUID;

public record ChessGameRegisteredEvent(
        UUID registrationId,
        String frontendUrl,
        String pictureUrl,
        List<ChessAchievementDefinition> availableAchievements,
        String messageType,
        String timestamp
) {
    public record ChessAchievementDefinition(
            String code,
            String name,
            String description
    ) {}
}
