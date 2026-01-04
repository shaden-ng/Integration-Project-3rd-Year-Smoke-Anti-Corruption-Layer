package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging;

import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.config.RabbitMQTopology;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.AchievementAcquiredMessage;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.PlatformAchievementRegistrationEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameFinishedEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameRegisteredEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.game.GameStartedEvent;
import be.kdg.anticorruptionlayer.infrastructure.rabbitmq.messaging.dto.platform.MoveMadeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class PlatformEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(PlatformEventPublisher.class);
    private final RabbitTemplate platformRabbitTemplate;

    public PlatformEventPublisher(@Qualifier("platformRabbitTemplate") RabbitTemplate platformRabbitTemplate) {
        this.platformRabbitTemplate = platformRabbitTemplate;
    }

    public void publishGameRegistration(GameRegisteredEvent event) {

    platformRabbitTemplate.convertAndSend(
            RabbitMQTopology.PLATFORM_EXCHANGE,
            "game.registered",
            event
    );
    logger.info("Successfully published game registration");
}

    public void publishGameStarted(GameStartedEvent event) {
        logger.debug("Publishing game started event: {}", event);
        platformRabbitTemplate.convertAndSend(
                RabbitMQTopology.PLATFORM_EXCHANGE,
                "game.started",
                event
        );
    }

    public void publishGameFinished(GameFinishedEvent event) {
        logger.debug("Publishing game finished event: {}", event);
        platformRabbitTemplate.convertAndSend(
                RabbitMQTopology.PLATFORM_EXCHANGE,
                "game.finished",
                event
        );
    }

    public void publishMoveMade(MoveMadeEvent event) {
        logger.debug("Publishing move made event: game {}, move {}", event.gameInstanceId(), event.moveNumber());
        platformRabbitTemplate.convertAndSend(
                RabbitMQTopology.PLATFORM_EXCHANGE,
                "platform.game.move.made",
                event
        );
    }

    public void publishAchievementRegistration(PlatformAchievementRegistrationEvent event) {
        logger.debug("Publishing register achievement event: {}", event);
        platformRabbitTemplate.convertAndSend(RabbitMQTopology.PLATFORM_EXCHANGE,
                "achievement.registration",
                event);
    }

    public void publishAchievementAcquired(AchievementAcquiredMessage event) {
        logger.debug("Publishing acquired achievement event: {}", event);
        platformRabbitTemplate.convertAndSend(RabbitMQTopology.PLATFORM_EXCHANGE,
                "achievement.acquired",
                event);
    }
}
