package be.kdg.anticorruptionlayer.rabbitMQ.messageSender.dto.registration;

import jakarta.validation.constraints.NotBlank;

public record RegisterAchievementOutputDto(
        @NotBlank String code,
        @NotBlank String name,
        @NotBlank String description
) {
}