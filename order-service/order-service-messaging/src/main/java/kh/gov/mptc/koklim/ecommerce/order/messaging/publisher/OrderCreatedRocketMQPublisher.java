package kh.gov.mptc.koklim.ecommerce.order.messaging.publisher;

import kh.gov.mptc.koklim.ecommerce.order.domain.event.OrderCreatedEvent;
import kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.publisher.OrderCreatedMessagePublisher;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.RocketMQProducer;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentOrderStatus;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentRequestModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedRocketMQPublisher implements OrderCreatedMessagePublisher {

    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(OrderCreatedEvent domainEvent) {
        String orderId = domainEvent.getOrder().getId().value().toString();
        log.info("Order created event published: {}", domainEvent);
        // map domain event (OrderCreatedEvent) to contract model (PaymentRequestModel)

        PaymentRequestModel paymentRequestModel = PaymentRequestModel.builder()
                .orderId(orderId)
                .customerId(domainEvent.getOrder().getCustomerId().value().toString())
                .price(domainEvent.getOrder().getPrice().getAmount())
                .paymentOrderStatus(PaymentOrderStatus.PENDING)
                .build();

        Message<PaymentRequestModel> message = MessageBuilder.withPayload(paymentRequestModel)
                .setHeader(MessageConst.PROPERTY_KEYS, "created")
                .setHeader(MessageConst.PROPERTY_KEYS, orderId)
                .build();

        rocketMQProducer.send("ecommerce_order", "created", message);
    }
}
