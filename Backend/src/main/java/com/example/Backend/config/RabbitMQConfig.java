package com.example.Backend.config;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ORDER_QUEUE = "flash_sale_orders";

    // This Bean tells Spring to automatically create the queue in RabbitMQ on startup
    @Bean
    public Queue orderQueue() {
        // The 'true' parameter means this queue is "Durable".
        // If the Docker container restarts, the queue (and its messages) will survive.
        return new Queue(ORDER_QUEUE, true);
    }
}