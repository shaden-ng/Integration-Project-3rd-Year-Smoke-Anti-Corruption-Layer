package be.kdg.anticorruptionlayer.application;

import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external.ChessGameRegisteredEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.RegisterAchievementOutputDto;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.RegisterGameOutputDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GameTranslationService {

    private static final Logger logger = LoggerFactory.getLogger(GameTranslationService.class);

    public RegisterGameOutputDto translateChessGameRegistration(ChessGameRegisteredEvent chessEvent) {
        logger.info("Translating chess game registration: {}", chessEvent.registrationId());

        List<RegisterAchievementOutputDto> achievements = translateAchievements(chessEvent.availableAchievements());

        return new RegisterGameOutputDto(
                chessEvent.registrationId(),
                "Chess Game",
                "A classic chess game implementation",
                BigDecimal.ZERO,
                chessEvent.frontendUrl() != null ? chessEvent.frontendUrl() : "",
                "Standard chess rules apply",
                achievements,
                List.of("Strategy", "Board Game", "Turn-based"),
                chessEvent.pictureUrl(),
                chessEvent.timestamp()
        );
    }

    private List<RegisterAchievementOutputDto> translateAchievements(
            List<ChessGameRegisteredEvent.ChessAchievementDefinition> chessAchievements) {

        if (chessAchievements == null || chessAchievements.isEmpty()) {
            return List.of();
        }

        return chessAchievements.stream()
                .map(achievement -> new RegisterAchievementOutputDto(
                        achievement.code(),
                        achievement.name(),
                        achievement.description()
                ))
                .toList();
    }
}
