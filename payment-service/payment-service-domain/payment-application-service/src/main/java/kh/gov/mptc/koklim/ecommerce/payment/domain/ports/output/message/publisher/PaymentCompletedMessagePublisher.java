package kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.message.publisher;

import kh.gov.mptc.koklim.ecommerce.domain.event.publisher.DomainEventPublisher;
import kh.gov.mptc.koklim.ecommerce.payment.domain.event.PaymentCompletedEvent;

public interface PaymentCompletedMessagePublisher extends DomainEventPublisher<PaymentCompletedEvent> {
}
