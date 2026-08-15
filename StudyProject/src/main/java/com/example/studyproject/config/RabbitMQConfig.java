package com.example.studyproject.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    /**
     * 声明 hello 队列（durable=true 表示持久化，新版 RabbitMQ 要求）
     */
    @Bean
    public Queue helloQueue() {
        return new Queue("hello", true);
    }
}