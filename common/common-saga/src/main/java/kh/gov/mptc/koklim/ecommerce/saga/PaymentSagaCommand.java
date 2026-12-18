package kh.gov.mptc.koklim.ecommerce.saga;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentSagaCommand(
        UUID orderId,
        UUID customerId,
        BigDecimal price
) {}
