package be.kdg.anticorruptionlayer.application;

import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external.*;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.AchievementAcquiredMessage;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.AchievementDto;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.PlatformAchievementRegistrationEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameFinishedEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameStartedEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.MoveMadeEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameRegisteredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class GameTranslationService {

    private static final Logger logger = LoggerFactory.getLogger(GameTranslationService.class);

    @Value("${chess.catalog.game.id:8496c496-a884-48ed-9bb3-7c3aa50fb8ca}")
    private UUID chessCatalogGameId;

    public GameRegisteredEvent translateChessGameRegistration(ChessGameRegisteredEvent chessEvent) {
        logger.info("Translating chess game registration: {}", chessEvent.registrationId());

        LocalDateTime timestamp = parseChessTimestamp(chessEvent.timestamp());

        return new GameRegisteredEvent(
                UUID.randomUUID(),
                timestamp,
                chessEvent.registrationId(),
                "Chess Game",
                "A classic chess game implementation",
                BigDecimal.ZERO,
                chessEvent.frontendUrl() != null ? chessEvent.frontendUrl() : "",
                2,
                2,
                chessEvent.pictureUrl(),
                chessEvent.pictureUrl(),
                new String[]{chessEvent.pictureUrl()},
                new String[]{"Browser", "Internet Connection"},
                new String[]{"Turn-based", "Strategy", "Board Game"},
                "External Chess Game",
                timestamp
        );
    }

    public GameStartedEvent translateChessGameCreated(ChessGameCreatedEvent chess) {
        logger.info("Translating Chess game created: {}", chess.gameId());

        List<UUID> playerIds = extractPlayerIds(chess.whitePlayer(), chess.blackPlayer());
        LocalDateTime timestamp = parseChessTimestamp(chess.timestamp());

        return new GameStartedEvent(
                UUID.randomUUID(),
                timestamp,
                chessCatalogGameId,
                chess.gameId(),
                playerIds
        );
    }

    public GameFinishedEvent translateChessGameEnded(ChessGameEndedEvent chess) {
        logger.info("Translating Chess game ended: {}, winner: {}", chess.gameId(), chess.winner());

        UUID winnerId = determineWinner(chess.winner(), chess.whitePlayer(), chess.blackPlayer());
        String gameEndResult = mapGameResult(chess.winner());
        LocalDateTime timestamp = parseChessTimestamp(chess.timestamp());

        return new GameFinishedEvent(
                UUID.randomUUID(),
                timestamp,
                chessCatalogGameId,
                chess.gameId(),
                winnerId,
                gameEndResult
        );
    }

    private List<UUID> extractPlayerIds(String whitePlayer, String blackPlayer) {
        List<UUID> playerIds = new ArrayList<>();

        if (whitePlayer != null) {
            UUID whiteId = extractPlayerId(whitePlayer);
            if (whiteId != null) {
                playerIds.add(whiteId);
            }
        }

        if (blackPlayer != null) {
            UUID blackId = extractPlayerId(blackPlayer);
            if (blackId != null) {
                playerIds.add(blackId);
            }
        }

        logger.debug("Extracted player IDs: {}", playerIds);
        return playerIds;
    }

    private UUID extractPlayerId(String player) {
        try {
            if (player.contains(":")) {
                String uuidPart = player.split(":")[0].trim();
                return UUID.fromString(uuidPart);
            } else {
                return UUID.fromString(player.trim());
            }
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to extract UUID from player string: {}", player, e);
            return null;
        }
    }

    private UUID determineWinner(String winner, String whitePlayer, String blackPlayer) {
        return switch (winner) {
            case "WHITE" -> extractPlayerId(whitePlayer);
            case "BLACK" -> extractPlayerId(blackPlayer);
            case "DRAW" -> null;
            default -> {
                logger.warn("Unknown winner designation: {}", winner);
                yield null;
            }
        };
    }

    private String mapGameResult(String winner) {
        return switch (winner) {
            case "WHITE" -> "FIRST_PLAYER_WIN";
            case "BLACK" -> "SECOND_PLAYER_WIN";
            case "DRAW" -> "DRAW";
            default -> {
                logger.warn("Unknown game result: {}, defaulting to CANCELLED", winner);
                yield "CANCELLED";
            }
        };
    }

    public MoveMadeEvent translateChessMoveMade(ChessMoveMadeEvent chess) {
        logger.info("Translating Chess move made: game {}, move {}", chess.gameId(), chess.moveNumber());

        UUID playerId = null;
        if ("WHITE".equals(chess.player())) {
            playerId = extractPlayerId(chess.whitePlayerId());
        } else if ("BLACK".equals(chess.player())) {
            playerId = extractPlayerId(chess.blackPlayerId());
        }

        LocalDateTime timestamp = parseChessTimestamp(chess.timestamp());

        String moveData = String.format(
                "{\"from\":\"%s\",\"to\":\"%s\",\"san\":\"%s\",\"player\":\"%s\",\"moveTime\":\"%s\"}",
                chess.fromSquare(),
                chess.toSquare(),
                chess.sanNotation(),
                chess.player(),
                chess.moveTime()
        );

        String gameState = chess.fenAfterMove();

        return new MoveMadeEvent(
                UUID.randomUUID(),
                timestamp,
                chessCatalogGameId,
                chess.gameId(),
                playerId,
                chess.moveNumber(),
                moveData,
                gameState
        );
    }

    private LocalDateTime parseChessTimestamp(Object timestamp) {
        try {
            if (timestamp instanceof LocalDateTime) {
                return (LocalDateTime) timestamp;
            } else if (timestamp instanceof String) {
                return LocalDateTime.parse((String) timestamp, DateTimeFormatter.ISO_DATE_TIME);
            } else {
                logger.warn("Unexpected timestamp type: {}, using current time", timestamp.getClass());
                return LocalDateTime.now();
            }
        } catch (Exception e) {
            logger.error("Failed to parse timestamp: {}, using current time", timestamp, e);
            return LocalDateTime.now();
        }
    }

    public PlatformAchievementRegistrationEvent translateAchievementRegistrationEvent(ChessGameRegisteredEvent registerEvent) {
        logger.info("Translating chess game achievements registration: {}", registerEvent.registrationId());
        LocalDateTime timestamp = parseChessTimestamp(registerEvent.timestamp());

        List<AchievementDto> dtos = registerEvent.availableAchievements().stream()
                .map(dto -> new AchievementDto(
                        dto.code(),
                        dto.description(),
                        "",
                        30,
                        "CUSTOM_PATTERN",
                        null,
                        false
                ))
                .toList();

        return new PlatformAchievementRegistrationEvent(
                UUID.randomUUID(),
                timestamp,
                registerEvent.registrationId(),
                "Chess Game",
                dtos
        );

    }

    public AchievementAcquiredMessage translateAchievementAcquiredEvent(AchievementAcquiredEvent achievementEvent) {
        LocalDateTime timestamp = parseChessTimestamp(achievementEvent.timestamp());

        return new AchievementAcquiredMessage(
                achievementEvent.playerId(),
                chessCatalogGameId,
                achievementEvent.achievementDescription(),
                timestamp
        );
    }
}