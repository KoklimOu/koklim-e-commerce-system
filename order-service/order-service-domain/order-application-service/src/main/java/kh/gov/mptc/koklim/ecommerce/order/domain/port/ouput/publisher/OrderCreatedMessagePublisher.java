package kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.publisher;

import kh.gov.mptc.koklim.ecommerce.domain.event.publisher.DomainEventPublisher;
import kh.gov.mptc.koklim.ecommerce.order.domain.event.OrderCreatedEvent;

public interface OrderCreatedMessagePublisher
        extends DomainEventPublisher<OrderCreatedEvent> {

}
