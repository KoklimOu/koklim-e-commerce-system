package kh.gov.mptc.koklim.ecommerce.order.messaging.saga;

import org.apache.seata.rm.tcc.api.BusinessActionContext;
import org.apache.seata.rm.tcc.api.BusinessActionContextParameter;
import org.apache.seata.saga.rm.api.CompensationBusinessAction;
import org.apache.seata.saga.rm.api.SagaTransactional;

import java.math.BigDecimal;

@SagaTransactional
public interface PaymentSagaStep {

    @CompensationBusinessAction(name = "payStep", compensationMethod = "refund")
    boolean pay(
            BusinessActionContext context,
            @BusinessActionContextParameter(paramName = "orderId") String orderId,
            @BusinessActionContextParameter(paramName = "customerId") String customerId,
            @BusinessActionContextParameter(paramName = "price") BigDecimal price
    );

    boolean refund(BusinessActionContext context);
}
