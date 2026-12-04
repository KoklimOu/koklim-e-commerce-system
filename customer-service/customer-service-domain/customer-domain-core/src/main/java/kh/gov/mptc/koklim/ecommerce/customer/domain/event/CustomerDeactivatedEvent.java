package kh.gov.mptc.koklim.ecommerce.customer.domain.event;

import kh.gov.mptc.koklim.ecommerce.customer.domain.entity.Customer;
import kh.gov.mptc.koklim.ecommerce.domain.event.DomainEvent;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.CustomerId;

import java.time.ZonedDateTime;

public class CustomerDeactivatedEvent implements DomainEvent<Customer> {
    private final CustomerId customerId;
    private final ZonedDateTime deactivatedAt;

    public CustomerDeactivatedEvent(CustomerId customerId, ZonedDateTime deactivatedAt){
        this.customerId = customerId;
        this.deactivatedAt = deactivatedAt;
    }

    public CustomerId getCustomerId() {
        return customerId;
    }

    public ZonedDateTime getDeactivatedAt() {
        return deactivatedAt;
    }
}
