package kh.gov.mptc.koklim.ecommerce.order.domain.usecase;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.OrderId;
import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CompleteOrderPaymentCommand;
import kh.gov.mptc.koklim.ecommerce.order.domain.entity.Order;
import kh.gov.mptc.koklim.ecommerce.order.domain.event.OrderPaidEvent;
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
public class CompleteOrderPaymentUseCase {

    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;

    @Transactional
    public void execute(CompleteOrderPaymentCommand completeOrderPaymentCommand) {
        log.info("Complete order payment");
        Order order = orderRepository.findById(new OrderId(UUID.fromString(completeOrderPaymentCommand.orderId())))
                .orElseThrow(() -> new OrderDomainException("Order could not be found!"));
        OrderPaidEvent orderPaidEvent = orderDomainService.payOrder(order);
        log.info("Order paid event: {}", orderPaidEvent);
        orderRepository.saveOrder(order);
    }

}
