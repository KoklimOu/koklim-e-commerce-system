package kh.gov.mptc.koklim.ecommerce.payment.domain.dto;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.PaymentStatus;

import java.util.UUID;

public record CreatePaymentResult(
        UUID paymentId,
        PaymentStatus paymentStatus
) {
}
