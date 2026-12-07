package kh.gov.mptc.koklim.ecommerce.payment.messaging.publisher;

import kh.gov.mptc.koklim.ecommerce.payment.domain.event.PaymentCompletedEvent;
import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.message.publisher.PaymentCompletedMessagePublisher;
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
public class PaymentCompletedRocketMQPublisher implements PaymentCompletedMessagePublisher {

    private final PaymentMessagingMapper paymentMessagingMapper;
    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(PaymentCompletedEvent domainEvent) {
        PaymentResponseModel paymentResponseModel = paymentMessagingMapper.toPaymentResponseModel(domainEvent);
        log.info("Publishing payment completed event for order ID: {}", paymentResponseModel);
        Message<PaymentResponseModel> msgPayload = MessageBuilder.withPayload(paymentResponseModel)
                .setHeader(MessageConst.PROPERTY_TAGS, "completed")
                .setHeader(MessageConst.PROPERTY_KEYS, paymentResponseModel.paymentId())
                .build();
        rocketMQProducer.send("ecommerce_payment", "completed", msgPayload);
    }
}
