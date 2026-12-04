package kh.gov.mptc.koklim.ecommerce.order.domain.event;

import kh.gov.mptc.koklim.ecommerce.domain.event.DomainEvent;
import kh.gov.mptc.koklim.ecommerce.order.domain.entity.Order;

import java.time.ZonedDateTime;

public abstract class OrderEvent implements DomainEvent<Order> {
    private final Order order;
    private final ZonedDateTime createdAt;

    public OrderEvent(Order order, ZonedDateTime createdAt) {
        this.order = order;
        this.createdAt = createdAt;
    }

    public Order getOrder() {
        return order;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }
}
