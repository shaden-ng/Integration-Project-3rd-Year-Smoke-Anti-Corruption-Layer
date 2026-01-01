package be.kdg.anticorruptionlayer.rabbitMQ.messageSender.dto;

import java.util.UUID;

public record AchievementOutputDto(
        UUID userId,
        UUID gameSessionId,
        String code,
        String timestamp
) {
}
