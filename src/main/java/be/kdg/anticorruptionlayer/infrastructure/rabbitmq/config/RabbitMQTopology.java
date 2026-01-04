package be.kdg.anticorruptionlayer.infrastructure.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String CHESS_EXCHANGE = "gameExchange";
    public static final String PLATFORM_EXCHANGE = "game-platform-exchange";

    public static final String ACL_REGISTER_QUEUE = "acl-register-game-queue";
    public static final String CHESS_GAME_CREATED_QUEUE = "acl-chess-game-created-queue";
    public static final String CHESS_GAME_ENDED_QUEUE = "acl-chess-game-ended-queue";
    public static final String CHESS_MOVE_MADE_QUEUE = "acl-chess-move-made-queue";
    public static final String CHESS_ACHIEVEMENT_ACQUIRED_QUEUE = "acl-achievement-acquired-queue";

    // RabbitAdmin for declaring queues on Chess RabbitMQ
    @Bean
    public RabbitAdmin chessRabbitAdmin(@Qualifier("chessConnectionFactory") ConnectionFactory chessConnectionFactory) {
        return new RabbitAdmin(chessConnectionFactory);
    }

    // Exchanges
    @Bean
    public TopicExchange chessExchange() {
        return new TopicExchange(CHESS_EXCHANGE);
    }

    @Bean
    public TopicExchange platformExchange() {
        return new TopicExchange(PLATFORM_EXCHANGE);
    }

    //Receiving from Chess Game

    // Game Registration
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

    @Bean
    Queue chessGameCreatedQueue() {
        return QueueBuilder.durable(CHESS_GAME_CREATED_QUEUE).build();
    }

    @Bean
    Binding chessGameCreatedBinding(Queue chessGameCreatedQueue, TopicExchange chessExchange) {
        return BindingBuilder.bind(chessGameCreatedQueue)
                .to(chessExchange)
                .with("game.created");
    }

    @Bean
    Queue chessGameEndedQueue() {
        return QueueBuilder.durable(CHESS_GAME_ENDED_QUEUE).build();
    }

    @Bean
    Binding chessGameEndedBinding(Queue chessGameEndedQueue, TopicExchange chessExchange) {
        return BindingBuilder.bind(chessGameEndedQueue)
                .to(chessExchange)
                .with("game.ended");
    }

    // Move Made
    @Bean
    Queue chessMoveMadeQueue() {
        return QueueBuilder.durable(CHESS_MOVE_MADE_QUEUE).build();
    }

    @Bean
    Binding chessMoveMadeBinding(Queue chessMoveMadeQueue, TopicExchange chessExchange) {
        return BindingBuilder.bind(chessMoveMadeQueue)
                .to(chessExchange)
                .with("move.made");
    }

    //Achievements
    @Bean
    Queue achievementAcquiredQueue(){
        return QueueBuilder.durable(CHESS_ACHIEVEMENT_ACQUIRED_QUEUE).build();
    }

    @Bean
    Binding achievementAcquiredBinding(Queue achievementAcquiredQueue, TopicExchange chessExchange) {
        return BindingBuilder.bind(achievementAcquiredQueue)
                .to(chessExchange)
                .with("achievement.acquired");
    }


}
