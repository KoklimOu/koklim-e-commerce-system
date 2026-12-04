package co.istad.chanchhaya.ecommerce.domain.event.publisher;

import co.istad.chanchhaya.ecommerce.domain.event.DomainEvent;

public interface DomainEventPublisher<T extends DomainEvent> {
    void publish(T domainEvent);
}
