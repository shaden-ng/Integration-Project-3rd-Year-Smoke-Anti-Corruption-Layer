package be.kdg.anticorruptionlayer.application;

import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external.ChessAchievementAcquiredEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external.ChessGameCreatedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external.ChessGameEndedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.AchievementCompletedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.GameFinishedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.GameStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class GameEventTranslationService {

    private static final Logger logger = LoggerFactory.getLogger(GameEventTranslationService.class);

    @Value("${chess.catalog.game.id:8496c496-a884-48ed-9bb3-7c3aa50fb8ca}")
    private UUID chessCatalogGameId;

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

    public AchievementCompletedEvent translateChessAchievement(ChessAchievementAcquiredEvent chess) {
        logger.info("Translating Chess achievement: {} for player: {}",
                chess.achievementType(), chess.playerId());

        LocalDateTime timestamp = parseChessTimestamp(chess.timestamp());

        return new AchievementCompletedEvent(
                UUID.randomUUID(),
                timestamp,
                chess.playerId(),
                chess.gameId(),
                chess.achievementType()
        );
    }
    //TODO I still need to see how you enter your info when playing chess; Expected format: "uuid:playerName" (e.g., "1a756c7e-a404-4b59-a07b-c291d9c58c3f:Admin")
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
}