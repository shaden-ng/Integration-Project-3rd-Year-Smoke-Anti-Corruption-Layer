package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform;

import java.time.LocalDateTime;
import java.util.UUID;

public record AchievementAcquiredDto(
        UUID playerId,
        UUID achievementId,
        LocalDateTime unlockedAt
) {
}