package kh.gov.mptc.koklim.ecommerce.order.messaging.saga;

import kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.saga.PaymentGatewayPort;
import kh.gov.mptc.koklim.ecommerce.saga.PaymentSagaCommand;
import kh.gov.mptc.koklim.ecommerce.saga.SagaReply;

import kh.gov.mptc.koklim.ecommerce.saga.SagaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RocketMQPaymentGatewayAdapter implements PaymentGatewayPort {

    private static final long TIMEOUT_MS = 5000L;
    private final RocketMQTemplate rocketMQTemplate;

    @Override
    public void pay(UUID orderId, UUID customerId, BigDecimal price) {
        PaymentSagaCommand cmd = new PaymentSagaCommand(orderId, customerId, price);
        SagaReply reply = rocketMQTemplate.sendAndReceive(SagaTopics.PAYMENT_PAY, cmd,
                SagaReply.class, TIMEOUT_MS);
        if (reply == null || !reply.success()) {
            log.error("Failed to pay order: {}", orderId);
            throw new IllegalStateException(reply != null ? reply.message() :
                    "payment-service pay timed out");
        }
    }

    @Override
    public void refund(UUID orderId, UUID customerId, BigDecimal price) {
        PaymentSagaCommand cmd = new PaymentSagaCommand(orderId, customerId, price);
        SagaReply reply = rocketMQTemplate.sendAndReceive(SagaTopics.PAYMENT_REFUND, cmd, SagaReply.class, TIMEOUT_MS);
        if (reply == null || !reply.success()) {
            throw new IllegalStateException(
                    reply != null ? reply.message() : "payment-service refund timed out");
        }
    }
}