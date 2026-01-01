package be.kdg.anticorruptionlayer.rabbitMQ.messageSender;

import be.kdg.anticorruptionlayer.rabbitMQ.config.RabbitMQTopology;
import be.kdg.anticorruptionlayer.rabbitMQ.messageSender.dto.AchievementOutputDto;
import be.kdg.anticorruptionlayer.rabbitMQ.messageSender.dto.GameResultMessageDto;
import be.kdg.anticorruptionlayer.rabbitMQ.messageSender.dto.registration.RegisterGameOutputDto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class MessageSendHandler {

    private final RabbitTemplate rabbitTemplate;

    public MessageSendHandler(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }


    public void sendGameResult(GameResultMessageDto game) {
        this.rabbitTemplate.convertAndSend(RabbitMQTopology.GAME_EVENTS_EXCHANGE,
                "game.result.acl",
                game);
    }

    public void registerGame(RegisterGameOutputDto game) {
        this.rabbitTemplate.convertAndSend(RabbitMQTopology.GAME_EVENTS_EXCHANGE,
                "game.register.acl", game);
    }

    public void acquireAchievement(AchievementOutputDto achievement) {
        this.rabbitTemplate.convertAndSend(RabbitMQTopology.GAME_EVENTS_EXCHANGE,
                "achievement.completed.chess", achievement);
    }
}
