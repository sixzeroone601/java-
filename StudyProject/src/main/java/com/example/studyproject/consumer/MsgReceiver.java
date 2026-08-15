package com.example.studyproject.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class MsgReceiver {

    /**
     * 监听 hello 队列，接收消息
     */
    @RabbitListener(queues = "hello")
    public void receive(String message) {
        System.out.println("收到消息: " + message);
    }
}