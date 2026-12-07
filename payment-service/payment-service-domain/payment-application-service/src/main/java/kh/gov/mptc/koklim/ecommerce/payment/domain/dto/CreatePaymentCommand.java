package kh.gov.mptc.koklim.ecommerce.payment.domain.dto;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.PaymentOrderStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatePaymentCommand(
        UUID paymentId,
        UUID orderId,
        UUID customerId,
        BigDecimal price,
        PaymentOrderStatus paymentOrderStatus
) {
}
