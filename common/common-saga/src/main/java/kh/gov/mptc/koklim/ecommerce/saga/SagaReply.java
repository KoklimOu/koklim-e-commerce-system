package kh.gov.mptc.koklim.ecommerce.saga;

import java.util.UUID;

public record SagaReply(
        UUID orderId,
        boolean success,
        String errorCode,
        String message
) {
    public static SagaReply ok(UUID orderId) {
        return new SagaReply(orderId, true, null, "OK");
    }

    public static SagaReply fail(UUID orderId, String errorCode, String message) {
        return new SagaReply(orderId, false, errorCode, message);
    }
}
