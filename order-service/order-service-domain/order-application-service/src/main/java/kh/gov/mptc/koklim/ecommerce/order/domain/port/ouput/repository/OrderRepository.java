package kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.repository;

import kh.gov.mptc.koklim.ecommerce.order.domain.entity.Order;

public interface OrderRepository {

    Order saveOrder(Order order);

}
