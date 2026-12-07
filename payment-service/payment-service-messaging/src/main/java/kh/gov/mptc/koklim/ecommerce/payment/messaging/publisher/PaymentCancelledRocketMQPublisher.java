package kh.gov.mptc.koklim.ecommerce.payment.messaging.publisher;

import kh.gov.mptc.koklim.ecommerce.payment.domain.event.PaymentCancelledEvent;
import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.message.publisher.PaymentCancelledMessagePublisher;
import kh.gov.mptc.koklim.ecommerce.payment.messaging.mapper.PaymentMessagingMapper;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.RocketMQProducer;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentResponseModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentCancelledRocketMQPublisher implements PaymentCancelledMessagePublisher {

    private final PaymentMessagingMapper paymentMessagingMapper;
    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(PaymentCancelledEvent domainEvent) {
        PaymentResponseModel paymentResponseModel = paymentMessagingMapper.toPaymentResponseModel(domainEvent);
        log.info("Publishing payment cancelled event for order ID: {}", paymentResponseModel);
        Message<PaymentResponseModel> msgPayload = MessageBuilder.withPayload(paymentResponseModel)
                .setHeader(MessageConst.PROPERTY_TAGS, "cancelled")
                .setHeader(MessageConst.PROPERTY_KEYS, paymentResponseModel.paymentId())
                .build();
        rocketMQProducer.send("ecommerce_payment", "cancelled", msgPayload);
    }
}
