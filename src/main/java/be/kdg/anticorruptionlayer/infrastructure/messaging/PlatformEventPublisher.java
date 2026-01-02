package be.kdg.anticorruptionlayer.infrastructure.messaging;

import be.kdg.anticorruptionlayer.infrastructure.config.RabbitMQTopology;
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
}
