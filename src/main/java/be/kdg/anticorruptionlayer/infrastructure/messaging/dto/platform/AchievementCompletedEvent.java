package be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform;

import java.time.LocalDateTime;
import java.util.UUID;

public record AchievementCompletedEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID userId,
        UUID gameSessionId,
        String code
) {
}
