package kh.gov.mptc.koklim.ecommerce.order.domain.dto;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.BusinessId;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.CustomerId;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.Money;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.StreetAddress;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateOrderCommand(
        UUID customerId,
        UUID businessId,
        BigDecimal price,
        CommandOrderAddress deliveryAddress,
        List<CommandOrderItem> items
) {
}
