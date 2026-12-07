package kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Builder
public record PaymentResponseModel(
        String paymentId,
        String orderId,
        String customerId,
        BigDecimal price,
        PaymentStatus paymentStatus,
        Instant createdAt,
        List<String> failureMessages
) {
}
