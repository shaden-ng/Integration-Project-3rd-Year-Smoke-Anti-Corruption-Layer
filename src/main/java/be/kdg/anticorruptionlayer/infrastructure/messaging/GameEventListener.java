package be.kdg.anticorruptionlayer.infrastructure.messaging;

import be.kdg.anticorruptionlayer.application.GameTranslationService;
import be.kdg.anticorruptionlayer.infrastructure.config.RabbitMQTopology;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.external.ChessGameRegisteredEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.RegisterGameOutputDto;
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

    @RabbitListener(queues = RabbitMQTopology.ACL_REGISTER_QUEUE)
    public void handleChessGameRegistration(ChessGameRegisteredEvent chessEvent) {
        logger.info("Received chess game registration event: {}", chessEvent.registrationId());

        RegisterGameOutputDto platformEvent = translationService.translateChessGameRegistration(chessEvent);
        platformPublisher.publishGameRegistration(platformEvent);

        logger.info("Published game registration to platform: {}", chessEvent.registrationId());
    }
}
