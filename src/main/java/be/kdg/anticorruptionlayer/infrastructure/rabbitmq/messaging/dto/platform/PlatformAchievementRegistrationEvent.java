package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PlatformAchievementRegistrationEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID gameId,
        String gameName,
        List<PlatformAchievementDto> achievements

) {
}
