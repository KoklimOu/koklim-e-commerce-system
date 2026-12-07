package kh.gov.mptc.koklim.ecommerce.payment.listener;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@RocketMQMessageListener(
        topic =
)

@Slf4j
@Component
public class PaymentRequestRocketMQListener extends RocketMQListener<PaymentRequestModel> {

}
