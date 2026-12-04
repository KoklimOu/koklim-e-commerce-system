package co.istad.chanchhaya.ecommerce.rocketmq.producer;

import org.springframework.messaging.Message;

public interface RocketMQProducer {
    void send(String topic, String tag, Message<?> message);
}
