package kh.gov.mptc.koklim.ecommerce.order.domain.service;

import kh.gov.mptc.koklim.ecommerce.order.domain.entity.Business;
import kh.gov.mptc.koklim.ecommerce.order.domain.entity.Order;
import kh.gov.mptc.koklim.ecommerce.order.domain.event.OrderCancelledEvent;
import kh.gov.mptc.koklim.ecommerce.order.domain.event.OrderCreatedEvent;
import kh.gov.mptc.koklim.ecommerce.order.domain.event.OrderPaidEvent;

import java.util.List;

public interface OrderDomainService {

    OrderCreatedEvent validateAndInitiateOrder(Order order, Business business);

    OrderPaidEvent payOrder(Order order);

    void approveOrder(Order order);

    OrderCancelledEvent cancelOrderPayment(Order order, List<String> failureMessages);

    void cancelOrder(Order order, List<String> failureMessages);
}
