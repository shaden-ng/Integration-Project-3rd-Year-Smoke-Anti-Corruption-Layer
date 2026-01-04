package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game;

import java.time.LocalDateTime;
import java.util.UUID;

public record GameFinishedEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID catalogGameId,
        UUID gameInstanceId,
        UUID winnerId,
        String gameEndResult
){

}
