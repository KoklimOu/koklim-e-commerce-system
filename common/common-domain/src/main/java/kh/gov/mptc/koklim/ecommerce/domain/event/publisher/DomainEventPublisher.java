package kh.gov.mptc.koklim.ecommerce.domain.event.publisher;

import kh.gov.mptc.koklim.ecommerce.domain.event.DomainEvent;

public interface DomainEventPublisher<T extends DomainEvent> {
    void publish(T domainEvent);
}
