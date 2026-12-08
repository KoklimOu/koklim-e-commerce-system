package kh.gov.mptc.koklim.ecommerce.order.domain.dto;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.PaymentStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Builder
public record CompleteOrderPaymentCommand(
        String paymentId,
        String orderId,
        String customerId,
        BigDecimal price,
        PaymentStatus paymentStatus,
        Instant createdAt,
        List<String> failureMessages
) {
}
