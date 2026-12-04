package co.istad.chanchhaya.ecommerce.order.messaging.publisher;

import co.istad.chanchhaya.ecommerce.order.domain.event.OrderCreatedEvent;
import co.istad.chanchhaya.ecommerce.order.domain.port.ouput.publisher.OrderCreatedMessagePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedRocketMQPublisher implements OrderCreatedMessagePublisher {
    @Override
    public void publish(OrderCreatedEvent domainEvent) {
        log.info("Order created event published: {}", domainEvent);
    }
}
