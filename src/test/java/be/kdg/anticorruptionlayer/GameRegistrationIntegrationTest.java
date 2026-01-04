package be.kdg.anticorruptionlayer;

import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.GameEventListener;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.PlatformEventPublisher;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external.ChessGameRegisteredEvent;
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
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Import(TestContainerConfig.class)
class GameRegistrationIntegrationTest {

    @MockitoBean
    private PlatformEventPublisher platformPublisher;

    @Autowired
    private GameEventListener gameEventListener;

    @Value("${chess.catalog.game.id:8496c496-a884-48ed-9bb3-7c3aa50fb8ca}")
    private UUID chessCatalogGameId;

    @Test
    void whenChessGameRegistered_thenTranslationIsCorrect() {
        // Given
        UUID gameId = chessCatalogGameId;
        ChessGameRegisteredEvent chessEvent = new ChessGameRegisteredEvent(
                gameId,
                "http://localhost:3333/game/" + gameId,
                "https://example.com/chess.png",
                List.of(
                        new ChessGameRegisteredEvent.ChessAchievementDefinition(
                                "FIRST_BLOOD",
                                "First Blood",
                                "Capture your opponent's first piece"
                        ),
                        new ChessGameRegisteredEvent.ChessAchievementDefinition(
                                "PAWN_POWER",
                                "Pawn Power",
                                "Promoted a pawn"
                        )
                ),
                "GAME_REGISTERED",
                LocalDateTime.now().toString()
        );

        // When
        gameEventListener.handleChessGameRegistration(chessEvent);

        // Then
        ArgumentCaptor<GameRegisteredEvent> captor = ArgumentCaptor.forClass(GameRegisteredEvent.class);
        verify(platformPublisher, timeout(2000)).publishGameRegistration(captor.capture());

        GameRegisteredEvent platformEvent = captor.getValue();
        assertThat(platformEvent).isNotNull();

        assertThat(platformEvent.eventId()).isNotNull();
        assertThat(platformEvent.timestamp()).isNotNull();
        assertThat(platformEvent.catalogGameId()).isEqualTo(gameId);

        assertThat(platformEvent.gameName()).isEqualTo("Chess Game");
        assertThat(platformEvent.gameDescription())
                .isEqualTo("A classic chess game implementation");

        assertThat(platformEvent.gameServiceUrl())
                .isEqualTo("http://localhost:3333/game/" + gameId);
        assertThat(platformEvent.displayImage())
                .isEqualTo("https://example.com/chess.png");

        assertThat(platformEvent.bannerImage()).isNotNull();
        assertThat(platformEvent.screenshots()).isNotEmpty();

        assertThat(platformEvent.minPlayers()).isGreaterThanOrEqualTo(1);
        assertThat(platformEvent.maxPlayers()).isGreaterThanOrEqualTo(platformEvent.minPlayers());

        assertThat(platformEvent.price()).isNotNull();
        assertThat(platformEvent.developer()).isNotBlank();
        assertThat(platformEvent.releaseDate()).isNotNull();

    }

    @Test
    void whenChessGameHasNoAchievements_thenTranslationStillWorks() {
        // Given
        UUID gameId = UUID.randomUUID();
        ChessGameRegisteredEvent chessEvent = new ChessGameRegisteredEvent(
                gameId,
                "http://localhost:3333/game/" + gameId,
                "https://example.com/chess.png",
                List.of(), // No achievements
                "GAME_REGISTERED",
                LocalDateTime.now().toString()
        );

        // When
        gameEventListener.handleChessGameRegistration(chessEvent);

        // Then
        ArgumentCaptor<GameRegisteredEvent> captor = ArgumentCaptor.forClass(GameRegisteredEvent.class);
        verify(platformPublisher, timeout(2000)).publishGameRegistration(captor.capture());

        GameRegisteredEvent platformEvent = captor.getValue();

        assertThat(platformEvent.catalogGameId()).isEqualTo(gameId);
    }
}
