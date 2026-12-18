package kh.gov.mptc.koklim.ecommerce.order.messaging.saga;

import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CommandOrderItem;
import kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.saga.StockReservationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.rm.tcc.api.BusinessActionContext;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class StockSagaStepImpl implements StockSagaStep {

    private final StockReservationPort stockReservationPort;
    private final JsonMapper jsonMapper;

    @Override
    public boolean reduceStock(
            BusinessActionContext context,
            String orderId,
            String businessId,
            List<CommandOrderItem> items) {
        log.info("Saga Step [ReduceStock]: orderId={} businessId={}", orderId, businessId);
        stockReservationPort.reduceStock(UUID.fromString(orderId), UUID.fromString(businessId), items);
        return true;
    }

    @Override
    public boolean restoreStock(BusinessActionContext context) {
        String orderId = String.valueOf(context.getActionContext("orderId"));
        String businessId = String.valueOf(context.getActionContext("businessId"));
        List<CommandOrderItem> items = jsonMapper.convertValue(
                context.getActionContext("items"),
                new TypeReference<List<CommandOrderItem>>() {}
        );
        log.info("Saga Compensation [RestoreStock]: orderId={} businessId={}", orderId, businessId);
        stockReservationPort.restoreStock(UUID.fromString(orderId), UUID.fromString(businessId), items);
        return true;
    }
}