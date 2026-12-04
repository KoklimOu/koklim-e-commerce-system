package kh.gov.mptc.koklim.ecommerce.order.domain.port.input;

import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CreateOrderCommand;

public interface ExplicitPort {

    void execute(CreateOrderCommand createOrderCommand);

}
