package be.kdg.anticorruptionlayer.infrastructure.messaging;

import be.kdg.anticorruptionlayer.application.GameEventTranslationService;
import be.kdg.anticorruptionlayer.infrastructure.config.RabbitMQTopology;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external.ChessAchievementAcquiredEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external.ChessGameCreatedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external.ChessGameEndedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.AchievementCompletedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.GameFinishedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.GameStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class GameEventListener {

    private static final Logger logger = LoggerFactory.getLogger(GameEventListener.class);

    private final GameEventTranslationService translationService;
    private final PlatformEventPublisher platformPublisher;

    public GameEventListener(
            GameEventTranslationService translationService,
            PlatformEventPublisher platformPublisher
    ) {
        this.translationService = translationService;
        this.platformPublisher = platformPublisher;
    }

    @RabbitListener(queues = RabbitMQTopology.CHESS_GAME_CREATED_QUEUE)
    public void handleChessGameCreated(ChessGameCreatedEvent chessEvent) {
        logger.info("Received chess game created event for game: {}", chessEvent.gameId());

        GameStartedEvent platformEvent = translationService.translateChessGameCreated(chessEvent);
        platformPublisher.publishGameStarted(platformEvent);

        logger.info("Published game started event to platform for game: {}", chessEvent.gameId());
    }

    @RabbitListener(queues = RabbitMQTopology.CHESS_GAME_ENDED_QUEUE)
    public void handleChessGameEnded(ChessGameEndedEvent chessEvent) {
        logger.info("Received chess game ended event for game: {}", chessEvent.gameId());

        GameFinishedEvent platformEvent = translationService.translateChessGameEnded(chessEvent);
        platformPublisher.publishGameFinished(platformEvent);

        logger.info("Published game finished event to platform for game: {}", chessEvent.gameId());
    }

    @RabbitListener(queues = RabbitMQTopology.CHESS_ACHIEVEMENT_ACQUIRED_QUEUE)
    public void handleChessAchievementAcquired(ChessAchievementAcquiredEvent chessEvent) {
        logger.info("Received chess achievement acquired event: {} for player: {}",
                chessEvent.achievementType(), chessEvent.playerId());

        AchievementCompletedEvent platformEvent = translationService.translateChessAchievement(chessEvent);
        platformPublisher.publishAchievementCompleted(platformEvent);

        logger.info("Published achievement completed event to platform: {}", chessEvent.achievementType());
    }
}
