package kh.gov.mptc.koklim.ecommerce.order.messaging.publisher;

import kh.gov.mptc.koklim.ecommerce.order.domain.event.OrderCreatedEvent;
import kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.publisher.OrderCreatedMessagePublisher;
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
