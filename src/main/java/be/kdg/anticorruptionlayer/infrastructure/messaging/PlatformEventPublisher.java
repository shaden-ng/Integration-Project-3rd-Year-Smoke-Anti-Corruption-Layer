package be.kdg.anticorruptionlayer.infrastructure.messaging;

import be.kdg.anticorruptionlayer.infrastructure.config.RabbitMQTopology;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.GameFinishedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.GameStartedEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.MoveMadeEvent;
import be.kdg.anticorruptionlayer.infrastructure.messaging.dto.platform.RegisterGameOutputDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class PlatformEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(PlatformEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public PlatformEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishGameRegistration(RegisterGameOutputDto game) {
        logger.info("Publishing game registration to platform: {}", game.id());

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.PLATFORM_EXCHANGE,
                "game.register.acl",
                game
        );
    }

    public void publishGameStarted(GameStartedEvent event) {
        logger.debug("Publishing game started event: {}", event);
        rabbitTemplate.convertAndSend(
                RabbitMQTopology.PLATFORM_EXCHANGE,
                "game.started",
                event
        );
    }

    public void publishGameFinished(GameFinishedEvent event) {
        logger.debug("Publishing game finished event: {}", event);
        rabbitTemplate.convertAndSend(
                RabbitMQTopology.PLATFORM_EXCHANGE,
                "game.finished",
                event
        );
    }

    public void publishMoveMade(MoveMadeEvent event) {
        logger.debug("Publishing move made event: game {}, move {}", event.gameSessionId(), event.moveNumber());
        rabbitTemplate.convertAndSend(
                RabbitMQTopology.PLATFORM_EXCHANGE,
                "move.made",
                event
        );
    }
}
