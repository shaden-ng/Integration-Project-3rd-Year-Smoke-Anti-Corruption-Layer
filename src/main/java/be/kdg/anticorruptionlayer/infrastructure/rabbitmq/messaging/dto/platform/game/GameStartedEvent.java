package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GameStartedEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID catalogGameId,
        UUID gameInstanceId,
        List<UUID> playerIds
){

}
