package kh.gov.mptc.koklim.ecommerce.order.domain.port.input;

import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CreateOrderCommand;
import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CreateOrderResult;

public interface CreateOrderInputPort {
    CreateOrderResult execute(CreateOrderCommand createOrderCommand);
}
