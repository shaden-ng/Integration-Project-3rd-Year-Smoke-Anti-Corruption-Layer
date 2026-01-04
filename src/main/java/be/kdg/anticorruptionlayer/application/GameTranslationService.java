package be.kdg.anticorruptionlayer.application;

import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external.*;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.AchievementAcquiredDto;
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

    //TODO I still need to see how they safe your user info when playing chess; Like this?: "uuid:playerName" (e.g., "1a756c7e-a404-4b59-a07b-c291d9c58c3f:Admin")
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
                yield "CANCELLED"; // fyi is the same as default -> "CANCELLED" but with logging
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

        return new MoveMadeEvent(
                UUID.randomUUID(),
                timestamp,
                chessCatalogGameId,
                chess.gameId(),
                playerId,
                chess.fromSquare(),
                chess.toSquare(),
                chess.sanNotation(),
                chess.moveNumber()
        );
    }

    //TODO need to see output chess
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

  /*  public PlatformAchievementDto translateAchievementAcquiredEvent() {

        return new PlatformAchievementDto(
        )
        return null;
    }*/

    public PlatformAchievementRegistrationEvent translateAchievementRegistrationEvent(ChessGameRegisteredEvent registerEvent) {
        logger.info("Translating chess game achievements registration: {}", registerEvent.registrationId());
        LocalDateTime timestamp = parseChessTimestamp(registerEvent.timestamp());

        List<AchievementDto> dtos = registerEvent.availableAchievements().stream()
                .map(dto -> new AchievementDto(
                        dto.code(),
                        dto.description(),
                        "",
                        30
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

    public AchievementDto translateAchievementAcquiredEvent(AchievementAcquiredEvent achievementEvent) {
        return new AchievementAcquiredDto(
                achievementEvent.playerId(),
                //achievementId , but how would chess service and ACL know the achievement id that is saved in platform??
                //when an acheivement is saved / registered to platfom after game registratoin, a random uuid is generated for each achievement.
                //here when a player acquires an achievement in chess, the acl needs to record that
                //played id, achievement id, unlocktime
                // but how would acl know the random generated id's for achievements here???
        )
    }
}