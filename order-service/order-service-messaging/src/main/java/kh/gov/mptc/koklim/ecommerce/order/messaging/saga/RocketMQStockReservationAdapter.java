package kh.gov.mptc.koklim.ecommerce.order.messaging.saga;

import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CommandOrderItem;
import kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.saga.StockReservationPort;
import kh.gov.mptc.koklim.ecommerce.saga.SagaReply;
import kh.gov.mptc.koklim.ecommerce.saga.SagaTopics;
import kh.gov.mptc.koklim.ecommerce.saga.StockSagaCommand;
import kh.gov.mptc.koklim.ecommerce.saga.StockSagaItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RocketMQStockReservationAdapter implements StockReservationPort {

    private static final long TIMEOUT_MS = 5000L;
    private final RocketMQTemplate rocketMQTemplate;

    @Override
    public void reduceStock(UUID orderId, UUID businessId, List<CommandOrderItem> items) {
        StockSagaCommand cmd = toSagaCommand(orderId, businessId, items);
        log.info("Sending ReduceStock via RocketMQ topic={} orderId={}", SagaTopics.BUSINESS_REDUCE_STOCK, orderId);
        SagaReply reply = rocketMQTemplate.sendAndReceive(
                SagaTopics.BUSINESS_REDUCE_STOCK, cmd, SagaReply.class, TIMEOUT_MS);
        if (reply == null || !reply.success()) {
            throw new IllegalStateException(
                    reply != null ? reply.message() : "business-service reduceStock timed out");
        }
    }

    @Override
    public void restoreStock(UUID orderId, UUID businessId, List<CommandOrderItem> items) {
        StockSagaCommand cmd = toSagaCommand(orderId, businessId, items);
        log.info("Sending RestoreStock via RocketMQ topic={} orderId={}", SagaTopics.BUSINESS_RESTORE_STOCK, orderId);
        SagaReply reply = rocketMQTemplate.sendAndReceive(
                SagaTopics.BUSINESS_RESTORE_STOCK, cmd, SagaReply.class, TIMEOUT_MS);
        if (reply == null || !reply.success()) {
            throw new IllegalStateException(
                    reply != null ? reply.message() : "business-service restoreStock timed out");
        }
    }

    private StockSagaCommand toSagaCommand(UUID orderId, UUID businessId, List<CommandOrderItem> items) {
        List<StockSagaItem> sagaItems = items.stream()
                .map(i -> new StockSagaItem(i.productId(), i.quantity()))
                .toList();
        return new StockSagaCommand(orderId, businessId, sagaItems);
    }
}
