package kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model;

import lombok.Builder;

@Builder
public record PaymentRequestModel(
        String orderId,
        String customerId
) {
}
