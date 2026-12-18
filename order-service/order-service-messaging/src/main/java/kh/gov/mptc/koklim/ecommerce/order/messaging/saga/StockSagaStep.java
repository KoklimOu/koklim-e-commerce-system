package kh.gov.mptc.koklim.ecommerce.order.messaging.saga;


import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CommandOrderItem;
import org.apache.seata.saga.rm.api.CompensationBusinessAction;
import org.apache.seata.saga.rm.api.SagaTransactional;
import org.apache.seata.rm.tcc.api.BusinessActionContext;
import org.apache.seata.rm.tcc.api.BusinessActionContextParameter;
import java.util.List;

@SagaTransactional
public interface StockSagaStep {

    @CompensationBusinessAction(name = "reduceStockStep", compensationMethod = "restoreStock")
    boolean reduceStock(
            BusinessActionContext context,
            @BusinessActionContextParameter(paramName = "orderId") String orderId,
            @BusinessActionContextParameter(paramName = "businessId") String businessId,
            @BusinessActionContextParameter(paramName = "items") List<CommandOrderItem> items
    );

    boolean restoreStock(BusinessActionContext context);

}