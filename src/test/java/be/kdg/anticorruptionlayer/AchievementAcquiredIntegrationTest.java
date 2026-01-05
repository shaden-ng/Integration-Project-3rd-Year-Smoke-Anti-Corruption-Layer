package be.kdg.anticorruptionlayer;

import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.GameEventListener;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.PlatformEventPublisher;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external.AchievementAcquiredEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.AchievementAcquiredMessage;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Import(TestContainerConfig.class)
class AchievementAcquiredIntegrationTest {

    @MockitoBean
    private PlatformEventPublisher platformPublisher;

    @Autowired
    private GameEventListener gameEventListener;

    @Value("${chess.catalog.game.id:8496c496-a884-48ed-9bb3-7c3aa50fb8ca}")
    private UUID chessCatalogGameId;

    @Test
    void whenChessAchievementAcquired_thenTranslationIsCorrect() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        String playerName = "GrandMaster123";
        String achievementType = "FIRST_BLOOD";
        String achievementDescription = "Capture your opponent's first piece";
        LocalDateTime eventTime = LocalDateTime.now();

        AchievementAcquiredEvent chessEvent = new AchievementAcquiredEvent(
                gameId,
                playerId,
                playerName,
                achievementType,
                achievementDescription,
                "ACHIEVEMENT_ACQUIRED",
                eventTime.toString()
        );

        gameEventListener.handleChessMoveMade(chessEvent);

        ArgumentCaptor<AchievementAcquiredMessage> captor =
                ArgumentCaptor.forClass(AchievementAcquiredMessage.class);
        verify(platformPublisher, timeout(2000)).publishAchievementAcquired(captor.capture());

        AchievementAcquiredMessage platformMessage = captor.getValue();
        assertThat(platformMessage).isNotNull();
        assertThat(platformMessage.playerId()).isEqualTo(playerId);
        assertThat(platformMessage.unlockedAt()).isNotNull();
        assertThat(platformMessage.gameId()).isEqualTo(chessCatalogGameId);
        assertThat(platformMessage.achievementDescription()).isEqualTo(achievementDescription);

    }

    @Test
    void whenMultiplePlayersAcquireAchievements_thenEachIsTranslatedCorrectly() {
        UUID gameId = UUID.randomUUID();
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();

        AchievementAcquiredEvent event1 = new AchievementAcquiredEvent(
                gameId,
                player1,
                "WhiteKnight",
                "FIRST_BLOOD",
                "Capture your opponent's first piece",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        AchievementAcquiredEvent event2 = new AchievementAcquiredEvent(
                gameId,
                player2,
                "BlackBishop",
                "PAWN_POWER",
                "Promoted a pawn",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        gameEventListener.handleChessMoveMade(event1);
        gameEventListener.handleChessMoveMade(event2);

        ArgumentCaptor<AchievementAcquiredMessage> captor =
                ArgumentCaptor.forClass(AchievementAcquiredMessage.class);
        verify(platformPublisher, timeout(2000).times(2)).publishAchievementAcquired(captor.capture());

        var messages = captor.getAllValues();
        assertThat(messages).hasSize(2);

        AchievementAcquiredMessage message1 = messages.get(0);
        assertThat(message1.playerId()).isEqualTo(player1);

        AchievementAcquiredMessage message2 = messages.get(1);
        assertThat(message2.playerId()).isEqualTo(player2);
        assertThat(message2.achievementDescription()).isEqualTo("Promoted a pawn");
        assertThat(message1.achievementDescription()).isEqualTo("Capture your opponent's first piece");

    }

    @Test
    void whenSamePlayerAcquiresMultipleAchievements_thenAllArePublished() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        String playerName = "ChessMaster";

        AchievementAcquiredEvent event1 = new AchievementAcquiredEvent(
                gameId,
                playerId,
                playerName,
                "FIRST_BLOOD",
                "Capture your opponent's first piece",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        AchievementAcquiredEvent event2 = new AchievementAcquiredEvent(
                gameId,
                playerId,
                playerName,
                "CHECKMATE_MASTER",
                "Win by checkmate",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        AchievementAcquiredEvent event3 = new AchievementAcquiredEvent(
                gameId,
                playerId,
                playerName,
                "PAWN_POWER",
                "Promoted a pawn",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        gameEventListener.handleChessMoveMade(event1);
        gameEventListener.handleChessMoveMade(event2);
        gameEventListener.handleChessMoveMade(event3);

        ArgumentCaptor<AchievementAcquiredMessage> captor =
                ArgumentCaptor.forClass(AchievementAcquiredMessage.class);
        verify(platformPublisher, timeout(2000).times(3)).publishAchievementAcquired(captor.capture());

        var messages = captor.getAllValues();
        assertThat(messages).hasSize(3);

        assertThat(messages)
                .extracting("playerId")
                .containsOnly(playerId);

        assertThat(messages)
                .extracting("achievementDescription")
                .containsExactly(
                        "Capture your opponent's first piece",
                        "Win by checkmate",
                        "Promoted a pawn"
                );

        assertThat(messages)
                .extracting("gameId")
                .containsOnly(chessCatalogGameId);
    }

    @Test
    void whenAchievementAcquired_thenCatalogGameIdIsUsedNotSessionGameId() {
        UUID sessionGameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        AchievementAcquiredEvent chessEvent = new AchievementAcquiredEvent(
                sessionGameId,
                playerId,
                "TestPlayer",
                "TEST_ACHIEVEMENT",
                "Test achievement description",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        gameEventListener.handleChessMoveMade(chessEvent);

        ArgumentCaptor<AchievementAcquiredMessage> captor =
                ArgumentCaptor.forClass(AchievementAcquiredMessage.class);
        verify(platformPublisher, timeout(2000)).publishAchievementAcquired(captor.capture());

        AchievementAcquiredMessage platformMessage = captor.getValue();

        assertThat(platformMessage.gameId()).isNotEqualTo(sessionGameId);
        assertThat(platformMessage.gameId()).isEqualTo(chessCatalogGameId);

    }

    @Test
    void whenAchievementWithDifferentTypes_thenDescriptionIsUsedInPlatform() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        AchievementAcquiredEvent chessEvent = new AchievementAcquiredEvent(
                gameId,
                playerId,
                "Player1",
                "CASTLING_KING",
                "Successfully castled kingside",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        gameEventListener.handleChessMoveMade(chessEvent);

        ArgumentCaptor<AchievementAcquiredMessage> captor =
                ArgumentCaptor.forClass(AchievementAcquiredMessage.class);
        verify(platformPublisher, timeout(2000)).publishAchievementAcquired(captor.capture());

        AchievementAcquiredMessage platformMessage = captor.getValue();

        assertThat(platformMessage.achievementDescription()).isEqualTo("Successfully castled kingside");
    }

    @Test
    void whenAchievementAcquired_thenTimestampIsParsedCorrectly() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        LocalDateTime specificTime = LocalDateTime.of(2024, 12, 25, 14, 30, 45);

        AchievementAcquiredEvent chessEvent = new AchievementAcquiredEvent(
                gameId,
                playerId,
                "SantaPlayer",
                "CHRISTMAS_SPECIAL",
                "Win a game on Christmas",
                "ACHIEVEMENT_ACQUIRED",
                specificTime.toString()
        );

        gameEventListener.handleChessMoveMade(chessEvent);

        ArgumentCaptor<AchievementAcquiredMessage> captor =
                ArgumentCaptor.forClass(AchievementAcquiredMessage.class);
        verify(platformPublisher, timeout(2000)).publishAchievementAcquired(captor.capture());

        AchievementAcquiredMessage platformMessage = captor.getValue();
        assertThat(platformMessage.unlockedAt()).isNotNull();
        assertThat(platformMessage.unlockedAt()).isInstanceOf(LocalDateTime.class);
    }

    @Test
    void whenAchievementAcquiredInDifferentGames_thenEachUsesCorrectCatalogId() {
        UUID player1 = UUID.randomUUID();
        UUID game1 = UUID.randomUUID();
        UUID game2 = UUID.randomUUID();

        AchievementAcquiredEvent eventGame1 = new AchievementAcquiredEvent(
                game1,
                player1,
                "ProPlayer",
                "WIN_GAME",
                "Win your first game",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        AchievementAcquiredEvent eventGame2 = new AchievementAcquiredEvent(
                game2,
                player1,
                "ProPlayer",
                "WIN_STREAK",
                "Win two games in a row",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );
        gameEventListener.handleChessMoveMade(eventGame1);
        gameEventListener.handleChessMoveMade(eventGame2);

        ArgumentCaptor<AchievementAcquiredMessage> captor =
                ArgumentCaptor.forClass(AchievementAcquiredMessage.class);
        verify(platformPublisher, timeout(2000).times(2)).publishAchievementAcquired(captor.capture());

        var messages = captor.getAllValues();

        assertThat(messages)
                .extracting("gameId")
                .containsOnly(chessCatalogGameId);
    }

    @Test
    void whenAchievementAcquired_thenPublisherIsCalledOnce() {
        AchievementAcquiredEvent chessEvent = new AchievementAcquiredEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "SinglePlayer",
                "SINGLE_ACHIEVEMENT",
                "Complete your first move",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );
        gameEventListener.handleChessMoveMade(chessEvent);
        verify(platformPublisher, timeout(2000).times(1))
                .publishAchievementAcquired(any(AchievementAcquiredMessage.class));

        verifyNoMoreInteractions(platformPublisher);
    }

    @Test
    void whenMultipleAchievementsWithSameTypeButDifferentDescriptions_thenBothArePublished() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        AchievementAcquiredEvent event1 = new AchievementAcquiredEvent(
                gameId,
                playerId,
                "Player",
                "CAPTURE",
                "Captured a pawn",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        AchievementAcquiredEvent event2 = new AchievementAcquiredEvent(
                gameId,
                playerId,
                "Player",
                "CAPTURE",
                "Captured a queen",
                "ACHIEVEMENT_ACQUIRED",
                LocalDateTime.now().toString()
        );

        gameEventListener.handleChessMoveMade(event1);
        gameEventListener.handleChessMoveMade(event2);

        ArgumentCaptor<AchievementAcquiredMessage> captor =
                ArgumentCaptor.forClass(AchievementAcquiredMessage.class);
        verify(platformPublisher, timeout(2000).times(2)).publishAchievementAcquired(captor.capture());

        var messages = captor.getAllValues();
        assertThat(messages).hasSize(2);

        assertThat(messages)
                .extracting("achievementDescription")
                .containsExactly("Captured a pawn", "Captured a queen");
    }
}