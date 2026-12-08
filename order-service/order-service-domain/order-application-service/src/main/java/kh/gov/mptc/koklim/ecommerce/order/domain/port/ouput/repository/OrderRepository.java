package kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.repository;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.OrderId;
import kh.gov.mptc.koklim.ecommerce.order.domain.entity.Order;

import java.util.Optional;

public interface OrderRepository {

    Order saveOrder(Order order);
    Optional<Order> findById(OrderId orderId);
}
