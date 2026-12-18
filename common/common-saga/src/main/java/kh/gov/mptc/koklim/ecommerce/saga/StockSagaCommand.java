package kh.gov.mptc.koklim.ecommerce.saga;

import java.util.List;
import java.util.UUID;

public record StockSagaCommand(
        UUID orderId,
        UUID businessId,
        List<StockSagaItem> items
) {}
