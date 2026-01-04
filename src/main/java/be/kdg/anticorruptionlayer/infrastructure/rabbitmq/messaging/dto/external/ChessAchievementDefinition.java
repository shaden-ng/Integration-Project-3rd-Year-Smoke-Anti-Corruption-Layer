package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external;
public record ChessAchievementDefinition(
        String code,
        String description
) {}