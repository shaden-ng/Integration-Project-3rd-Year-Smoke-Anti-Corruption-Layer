package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform;

import jakarta.validation.constraints.NotBlank;

public record RegisterAchievementOutputDto(
        @NotBlank String code,
        @NotBlank String name,
        @NotBlank String description
) {
}
