package kh.gov.mptc.koklim.ecommerce.order.domain.dto;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.OrderId;

import java.util.UUID;

public record CreateOrderResult(
        UUID orderId
) {
}
