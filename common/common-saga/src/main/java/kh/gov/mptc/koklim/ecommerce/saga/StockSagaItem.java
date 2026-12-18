package kh.gov.mptc.koklim.ecommerce.saga;

import java.util.UUID;

public record StockSagaItem(
        UUID productId,
        Integer quantity
) {}
