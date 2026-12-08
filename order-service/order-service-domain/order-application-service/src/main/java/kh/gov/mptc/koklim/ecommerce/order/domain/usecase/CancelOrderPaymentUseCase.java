package kh.gov.mptc.koklim.ecommerce.order.domain.usecase;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.OrderId;
import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CancelOrderPaymentCommand;
import kh.gov.mptc.koklim.ecommerce.order.domain.entity.Order;
import kh.gov.mptc.koklim.ecommerce.order.domain.exception.OrderDomainException;
import kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.repository.OrderRepository;
import kh.gov.mptc.koklim.ecommerce.order.domain.service.OrderDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class CancelOrderPaymentUseCase {

    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;

    @Transactional
    public void execute(CancelOrderPaymentCommand cancelOrderPaymentCommand) {
        log.info("Cancel order payment: {}", cancelOrderPaymentCommand);
        Order order = orderRepository.findById(new OrderId(UUID.fromString(cancelOrderPaymentCommand.orderId())))
                .orElseThrow(() -> new OrderDomainException("Order could not be found!"));
        orderDomainService.cancelOrder(order, cancelOrderPaymentCommand.failureMessages());
        orderRepository.saveOrder(order);
        log.info("Order with id: {} is cancelled", order.getId().value());
    }

}
