package be.kdg.anticorruptionlayer.infrastructure.config;

import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PlatformRabbitMQConfig {

    // Platform RabbitMQ connection (for SENDING events to platform)
    @Bean(name = "platformConnectionFactory")
    public ConnectionFactory platformConnectionFactory(
            @org.springframework.beans.factory.annotation.Value("${platform.rabbitmq.host:localhost}") String host,
            @org.springframework.beans.factory.annotation.Value("${platform.rabbitmq.port:5675}") int port,
            @org.springframework.beans.factory.annotation.Value("${platform.rabbitmq.username:user}") String username,
            @org.springframework.beans.factory.annotation.Value("${platform.rabbitmq.password:password}") String password) {

        CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
        connectionFactory.setHost(host);
        connectionFactory.setPort(port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        return connectionFactory;
    }

    @Bean(name = "platformRabbitTemplate")
    public RabbitTemplate platformRabbitTemplate(
            @Qualifier("platformConnectionFactory") ConnectionFactory platformConnectionFactory) {

        RabbitTemplate rabbitTemplate = new RabbitTemplate(platformConnectionFactory);
        rabbitTemplate.setMessageConverter(new JacksonJsonMessageConverter());
        return rabbitTemplate;
    }
}
