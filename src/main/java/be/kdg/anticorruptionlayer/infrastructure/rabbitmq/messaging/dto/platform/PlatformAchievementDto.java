package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform;

public record PlatformAchievementDto (
        String name,
        String description,
        String iconUrl,
        int pointsReward
){
}
