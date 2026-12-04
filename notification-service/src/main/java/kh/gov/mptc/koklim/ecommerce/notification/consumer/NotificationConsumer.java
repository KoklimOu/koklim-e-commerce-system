package kh.gov.mptc.koklim.ecommerce.notification.consumer;

import kh.gov.mptc.koklim.ecommerce.notification.dto.NotificationDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_notification",
        consumerGroup = "${spring.application.name}-group"
)
public class NotificationConsumer implements RocketMQListener<NotificationDto> {
    @Override
    public void onMessage(NotificationDto message) {
        log.info("Received notification: {} = {}",
                message.getKey(),
                message.getMessage());
    }
}
