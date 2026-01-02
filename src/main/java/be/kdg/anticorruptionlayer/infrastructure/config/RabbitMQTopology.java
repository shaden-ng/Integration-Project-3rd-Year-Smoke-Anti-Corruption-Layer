package be.kdg.anticorruptionlayer.infrastructure.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String CHESS_EXCHANGE = "gameExchange";

    public static final String PLATFORM_EXCHANGE = "game-platform-exchange";

    public static final String ACL_REGISTER_QUEUE = "acl-register-game-queue";


    @Bean
    public TopicExchange chessExchange() {
        return new TopicExchange(CHESS_EXCHANGE);
    }

    @Bean
    public TopicExchange platformExchange() {
        return new TopicExchange(PLATFORM_EXCHANGE);
    }

    //Sending to Platform
    @Bean
    Queue aclRegisterGameQueue() {
        return QueueBuilder.durable(ACL_REGISTER_QUEUE).build();
    }

    @Bean
    Binding aclRegisterBinding(Queue aclRegisterGameQueue, TopicExchange chessExchange) {
        return BindingBuilder.bind(aclRegisterGameQueue)
                .to(chessExchange)
                .with("game.registered");
    }

}
