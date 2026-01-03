package be.kdg.anticorruptionlayer;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

@Configuration
public class TestContainerConfig {

    @Bean
    @ServiceConnection
    RabbitMQContainer rabbitMQContainer(){
        return new RabbitMQContainer(DockerImageName.parse("rabbitmq:3.13-alpine"))
                .withStartupTimeout(Duration.ofMinutes(2));
    }

}