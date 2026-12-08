package kh.gov.mptc.koklim.ecommerce.order.messaging.listener;

import kh.gov.mptc.koklim.ecommerce.order.domain.usecase.CancelOrderPaymentUseCase;
import kh.gov.mptc.koklim.ecommerce.order.domain.usecase.CompleteOrderPaymentUseCase;
import kh.gov.mptc.koklim.ecommerce.order.messaging.mapper.OrderMessagingMapper;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.consumer.RocketMQConsumer;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentResponseModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@RocketMQMessageListener(
        topic = "ecommerce_payment",
        consumerGroup = "${spring.application.name}"
)
@Component
@Slf4j
public class PaymentResponseRocketMQListener extends RocketMQConsumer<PaymentResponseModel> {

    private final CompleteOrderPaymentUseCase completeOrderPaymentUseCase;
    private final CancelOrderPaymentUseCase cancelOrderPaymentUseCase;
    private final OrderMessagingMapper orderMessagingMapper;

    protected PaymentResponseRocketMQListener(JsonMapper jsonMapper,
                                              CompleteOrderPaymentUseCase completeOrderPaymentUseCase,
                                              OrderMessagingMapper orderMessagingMapper,
                                              CancelOrderPaymentUseCase cancelOrderPaymentUseCase) {
        super(jsonMapper);
        this.completeOrderPaymentUseCase = completeOrderPaymentUseCase;
        this.orderMessagingMapper = orderMessagingMapper;
        this.cancelOrderPaymentUseCase = cancelOrderPaymentUseCase;
    }

    @Override
    protected void handle(Message<PaymentResponseModel> message) {
        PaymentResponseModel paymentResponseModel = message.getPayload();
        log.info("Payment response received: {}", paymentResponseModel);
        switch (paymentResponseModel.paymentStatus()) {
            case COMPLETED -> completeOrderPaymentUseCase.execute(
                    orderMessagingMapper.paymentResponseModelToCompleteOrderPaymentCommand(
                            paymentResponseModel
                    )
            );
            case CANCELLED, FAILED -> cancelOrderPaymentUseCase.execute(
                    orderMessagingMapper.paymentResponseModelToCancelOrderPaymentCommand(
                            paymentResponseModel
                    )
            );
        }
    }
}
