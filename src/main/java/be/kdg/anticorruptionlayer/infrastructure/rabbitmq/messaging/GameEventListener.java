package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging;

import be.kdg.anticorruptionlayer.application.GameTranslationService;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.config.RabbitMQTopology;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.external.*;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.AchievementAcquiredMessage;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.AchievementDto;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.PlatformAchievementRegistrationEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameFinishedEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameRegisteredEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameStartedEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.MoveMadeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class GameEventListener {

    private static final Logger logger = LoggerFactory.getLogger(GameEventListener.class);

    private final GameTranslationService translationService;
    private final PlatformEventPublisher platformPublisher;

    public GameEventListener(
            GameTranslationService translationService,
            PlatformEventPublisher platformPublisher
    ) {
        this.translationService = translationService;
        this.platformPublisher = platformPublisher;
    }

    @RabbitListener(queues = RabbitMQTopology.ACL_REGISTER_QUEUE, containerFactory = "chessRabbitListenerContainerFactory")
    public void handleChessGameRegistration(ChessGameRegisteredEvent chessEvent) {
        logger.info("Received chess game registration event: {}", chessEvent.registrationId());

        GameRegisteredEvent platformEvent = translationService.translateChessGameRegistration(chessEvent);
        PlatformAchievementRegistrationEvent achievementEvent = translationService.translateAchievementRegistrationEvent(chessEvent);

        platformPublisher.publishGameRegistration(platformEvent);
        platformPublisher.publishAchievementRegistration(achievementEvent);

        logger.info("Published game a achievement registration to platform: {}", platformEvent.catalogGameId());
    }

    @RabbitListener(queues = RabbitMQTopology.CHESS_GAME_CREATED_QUEUE, containerFactory = "chessRabbitListenerContainerFactory")
    public void handleChessGameCreated(ChessGameCreatedEvent chessEvent) {
        logger.info("Received chess game created event for game: {}", chessEvent.gameId());

        GameStartedEvent platformEvent = translationService.translateChessGameCreated(chessEvent);
        platformPublisher.publishGameStarted(platformEvent);

        logger.info("Published game started event to platform for game: {}", chessEvent.gameId());
    }

    @RabbitListener(queues = RabbitMQTopology.CHESS_GAME_ENDED_QUEUE, containerFactory = "chessRabbitListenerContainerFactory")
    public void handleChessGameEnded(ChessGameEndedEvent chessEvent) {
        logger.info("Received chess game ended event for game: {}", chessEvent.gameId());

        GameFinishedEvent platformEvent = translationService.translateChessGameEnded(chessEvent);
        platformPublisher.publishGameFinished(platformEvent);

        logger.info("Published game finished event to platform for game: {}", chessEvent.gameId());
    }

    @RabbitListener(queues = RabbitMQTopology.CHESS_MOVE_MADE_QUEUE, containerFactory = "chessRabbitListenerContainerFactory")
    public void handleChessMoveMade(ChessMoveMadeEvent chessEvent) {
        logger.info("Received chess move made event: game {}, move {}", chessEvent.gameId(), chessEvent.moveNumber());

        MoveMadeEvent platformEvent = translationService.translateChessMoveMade(chessEvent);
        platformPublisher.publishMoveMade(platformEvent);

        logger.debug("Published move made event to platform: game {}, move {}", chessEvent.gameId(), chessEvent.moveNumber());
    }

    @RabbitListener(queues = RabbitMQTopology.CHESS_ACHIEVEMENT_ACQUIRED_QUEUE, containerFactory = "chessRabbitListenerContainerFactory")
    public void handleChessMoveMade(AchievementAcquiredEvent achievementEvent) {
        logger.info("Received chess achievement! game {}, achievement {}", achievementEvent.gameId(), achievementEvent.achievementDescription());

        //todo acquire achievement translation & send to platform
        AchievementAcquiredMessage platformEvent = translationService.translateAchievementAcquiredEvent(achievementEvent);
        platformPublisher.publishAchievementAcquired(platformEvent);
        logger.debug("Published achievement event to platform: game {}, achievement {}", achievementEvent.gameId(), achievementEvent.achievementDescription());
    }
}
