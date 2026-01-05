package be.kdg.anticorruptionlayer;

import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.GameEventListener;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.PlatformEventPublisher;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external.ChessAchievementDefinition;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external.ChessGameRegisteredEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.PlatformAchievementRegistrationEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameRegisteredEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Import(TestContainerConfig.class)
class AchievementRegistrationIntegrationTest {

    @MockitoBean
    private PlatformEventPublisher platformPublisher;

    @Autowired
    private GameEventListener gameEventListener;

    @Value("${chess.catalog.game.id:8496c496-a884-48ed-9bb3-7c3aa50fb8ca}")
    private UUID chessCatalogGameId;

    @Test
    void whenChessGameRegistered_thenAchievementsAreAlsoRegistered() {
        UUID gameId = chessCatalogGameId;
        List<ChessAchievementDefinition> achievements = List.of(
                new ChessAchievementDefinition(
                        "FIRST_BLOOD",
                        "Capture your opponent's first piece"
                ),
                new ChessAchievementDefinition(
                        "PAWN_POWER",
                        "Promoted a pawn"
                ),
                new ChessAchievementDefinition(
                        "CHECKMATE_MASTER",
                        "Win by checkmate"
                )
        );

        ChessGameRegisteredEvent chessEvent = new ChessGameRegisteredEvent(
                gameId,
                "http://localhost:3333/game/" + gameId,
                "https://example.com/chess.png",
                achievements,
                "GAME_REGISTERED",
                LocalDateTime.now().toString()
        );

        gameEventListener.handleChessGameRegistration(chessEvent);

        verify(platformPublisher, timeout(2000)).publishGameRegistration(any(GameRegisteredEvent.class));

        ArgumentCaptor<PlatformAchievementRegistrationEvent> captor =
                ArgumentCaptor.forClass(PlatformAchievementRegistrationEvent.class);
        verify(platformPublisher, timeout(2000)).publishAchievementRegistration(captor.capture());

        PlatformAchievementRegistrationEvent achievementEvent = captor.getValue();
        assertThat(achievementEvent).isNotNull();
        assertThat(achievementEvent.eventId()).isNotNull();
        assertThat(achievementEvent.timestamp()).isNotNull();
        assertThat(achievementEvent.gameName()).isEqualTo("Chess Game");

        assertThat(achievementEvent.achievements()).hasSize(3);

        assertThat(achievementEvent.achievements())
                .extracting("name")
                .containsExactlyInAnyOrder("FIRST_BLOOD", "PAWN_POWER", "CHECKMATE_MASTER");

        assertThat(achievementEvent.achievements())
                .extracting("description")
                .containsExactlyInAnyOrder(
                        "Capture your opponent's first piece",
                        "Promoted a pawn",
                        "Win by checkmate"
                );

        assertThat(achievementEvent.achievements())
                .allMatch(achievement -> achievement.pointsReward() == 30);
    }

    @Test
    void whenChessGameHasNoAchievements_thenEmptyAchievementListIsRegistered() {
        UUID gameId = UUID.randomUUID();
        ChessGameRegisteredEvent chessEvent = new ChessGameRegisteredEvent(
                gameId,
                "http://localhost:3333/game/" + gameId,
                "https://example.com/chess.png",
                List.of(), //no achievements
                "GAME_REGISTERED",
                LocalDateTime.now().toString()
        );

        gameEventListener.handleChessGameRegistration(chessEvent);

        ArgumentCaptor<PlatformAchievementRegistrationEvent> captor =
                ArgumentCaptor.forClass(PlatformAchievementRegistrationEvent.class);
        verify(platformPublisher, timeout(2000)).publishAchievementRegistration(captor.capture());

        PlatformAchievementRegistrationEvent achievementEvent = captor.getValue();
        assertThat(achievementEvent).isNotNull();
        assertThat(achievementEvent.achievements()).isEmpty();
    }

    @Test
    void whenChessGameRegistered_thenBothPublishersAreCalled() {
        UUID gameId = chessCatalogGameId;
        ChessGameRegisteredEvent chessEvent = new ChessGameRegisteredEvent(
                gameId,
                "http://localhost:3333/game/" + gameId,
                "https://example.com/chess.png",
                List.of(
                        new ChessAchievementDefinition("ACH_1", "Description 1")
                ),
                "GAME_REGISTERED",
                LocalDateTime.now().toString()
        );

        gameEventListener.handleChessGameRegistration(chessEvent);

        verify(platformPublisher, timeout(2000).times(1))
                .publishGameRegistration(any(GameRegisteredEvent.class));
        verify(platformPublisher, timeout(2000).times(1))
                .publishAchievementRegistration(any(PlatformAchievementRegistrationEvent.class));
    }

    @Test
    void whenMultipleAchievements_thenAllAreTranslatedCorrectly() {
        // Given
        UUID gameId = UUID.randomUUID();
        List<ChessAchievementDefinition> manyAchievements = List.of(
                new ChessAchievementDefinition("FIRST_BLOOD", "Capture your opponent's first piece"),
                new ChessAchievementDefinition("PAWN_POWER", "Promoted a pawn"),
                new ChessAchievementDefinition("SPEEDY_VICTORY", "Win in under 20 moves"),
                new ChessAchievementDefinition("SPEED_DEMON", "Make a move in under 5 second"),
                new ChessAchievementDefinition("WINNER_WINNER_CHICKEN_DINNER", "Winner winner chicken dinner"),

                new ChessAchievementDefinition("CASTLE_TIME", "Castle kingside or queenside"),
                new ChessAchievementDefinition("ROOKIE_MOVE", "Move your rook for the first time"),
                new ChessAchievementDefinition("PAWN_STORM", "Make 3 pawn moves in a row")
        );

        ChessGameRegisteredEvent chessEvent = new ChessGameRegisteredEvent(
                gameId,
                "http://localhost:3333/game/" + gameId,
                "https://example.com/chess.png",
                manyAchievements,
                "GAME_REGISTERED",
                LocalDateTime.now().toString()
        );

        gameEventListener.handleChessGameRegistration(chessEvent);

        ArgumentCaptor<PlatformAchievementRegistrationEvent> captor =
                ArgumentCaptor.forClass(PlatformAchievementRegistrationEvent.class);
        verify(platformPublisher, timeout(2000)).publishAchievementRegistration(captor.capture());

        PlatformAchievementRegistrationEvent achievementEvent = captor.getValue();

        assertThat(achievementEvent.achievements()).hasSize(8);

        assertThat(achievementEvent.achievements())
                .extracting("name")
                .containsExactlyInAnyOrder(
                        "FIRST_BLOOD",
                        "PAWN_POWER",
                        "SPEEDY_VICTORY",
                        "SPEED_DEMON",
                        "WINNER_WINNER_CHICKEN_DINNER",
                        "CASTLE_TIME",
                        "ROOKIE_MOVE",
                        "PAWN_STORM");

        assertThat(achievementEvent.achievements())
                .extracting("description")
                .containsExactlyInAnyOrder(
                        "Capture your opponent's first piece",
                        "Promoted a pawn",
                        "Win in under 20 moves",
                        "Make a move in under 5 second",
                        "Winner winner chicken dinner",
                        "Castle kingside or queenside",
                        "Move your rook for the first time",
                        "Make 3 pawn moves in a row"
                );
    }
}