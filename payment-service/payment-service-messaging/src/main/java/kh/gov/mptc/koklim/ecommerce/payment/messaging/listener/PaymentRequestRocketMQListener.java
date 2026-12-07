package kh.gov.mptc.koklim.ecommerce.payment.messaging.listener;

import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.input.message.PaymentRequestMessageListener;
import kh.gov.mptc.koklim.ecommerce.payment.messaging.mapper.PaymentMessagingMapper;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.consumer.RocketMQConsumer;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentOrderStatus;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentRequestModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;


@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_payment",
        consumerGroup = "${spring.application.name}-group"
)
public class PaymentRequestRocketMQListener extends RocketMQConsumer<PaymentRequestModel> {

    private final PaymentRequestMessageListener paymentRequestMessageListener;
    private final PaymentMessagingMapper paymentMessagingMapper;

    protected PaymentRequestRocketMQListener(
            JsonMapper jsonMapper,
            PaymentRequestMessageListener paymentRequestMessageListener,
            PaymentMessagingMapper paymentMessagingMapper
    ) {
        super(jsonMapper);
        this.paymentRequestMessageListener = paymentRequestMessageListener;
        this.paymentMessagingMapper = paymentMessagingMapper;
    }

    @Override
    protected void handle(Message<PaymentRequestModel> message) {
        PaymentRequestModel paymentRequestModel = message.getPayload();
        log.info("Received payment request: {}", paymentRequestModel);

        if (paymentRequestModel.paymentOrderStatus() == PaymentOrderStatus.PENDING) {
            paymentRequestMessageListener.completePayment(
                    paymentMessagingMapper.toCreatePaymentCommand(paymentRequestModel)
            );
            log.info("Payment order status is PENDING {}", paymentRequestModel.orderId());
        } else if (paymentRequestModel.paymentOrderStatus() == PaymentOrderStatus.CANCELLED) {
            log.info("Payment order status is CANCELLED {}", paymentRequestModel.orderId());
            paymentRequestMessageListener.cancelPayment(
                    paymentMessagingMapper.toCreatePaymentCommand(paymentRequestModel)
            );
        }
    }
}
