package co.istad.chanchhaya.ecommerce.order.domain.port.ouput.publisher;

import co.istad.chanchhaya.ecommerce.domain.event.publisher.DomainEventPublisher;
import co.istad.chanchhaya.ecommerce.order.domain.event.OrderCreatedEvent;

public interface OrderCreatedMessagePublisher
        extends DomainEventPublisher<OrderCreatedEvent> {

}
