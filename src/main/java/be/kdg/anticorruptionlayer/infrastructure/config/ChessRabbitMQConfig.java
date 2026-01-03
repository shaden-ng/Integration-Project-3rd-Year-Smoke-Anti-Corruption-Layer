package be.kdg.anticorruptionlayer.infrastructure.config;

import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChessRabbitMQConfig {

    // Chess RabbitMQ connection (for RECEIVING events from chess game)
    @Primary
    @Bean(name = "chessConnectionFactory")
    public ConnectionFactory chessConnectionFactory(
            @org.springframework.beans.factory.annotation.Value("${chess.rabbitmq.host:localhost}") String host,
            @org.springframework.beans.factory.annotation.Value("${chess.rabbitmq.port:5672}") int port,
            @org.springframework.beans.factory.annotation.Value("${chess.rabbitmq.username:user}") String username,
            @org.springframework.beans.factory.annotation.Value("${chess.rabbitmq.password:password}") String password) {

        CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
        connectionFactory.setHost(host);
        connectionFactory.setPort(port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        return connectionFactory;
    }

    @Primary
    @Bean(name = "chessRabbitListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory chessRabbitListenerContainerFactory(
            @Qualifier("chessConnectionFactory") ConnectionFactory chessConnectionFactory) {

        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(chessConnectionFactory);
        factory.setMessageConverter(new JacksonJsonMessageConverter());
        return factory;
    }
}
