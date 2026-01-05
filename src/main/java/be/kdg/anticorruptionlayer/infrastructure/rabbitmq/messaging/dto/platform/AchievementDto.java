package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform;

public record AchievementDto(
        String name,
        String description,
        String iconUrl,
        int pointsReward,
        String criteriaType,
        String criteriaConfig,
        boolean requiresProgress
){
}
