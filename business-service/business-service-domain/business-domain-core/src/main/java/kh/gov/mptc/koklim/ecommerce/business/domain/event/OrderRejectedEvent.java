package kh.gov.mptc.koklim.ecommerce.business.domain.event;

import kh.gov.mptc.koklim.ecommerce.business.domain.entity.OrderApproval;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.BusinessId;

import java.time.ZonedDateTime;
import java.util.List;

public class OrderRejectedEvent extends OrderApprovalEvent {
    public OrderRejectedEvent(OrderApproval orderApproval, BusinessId businessId, List<String> failureMessages, ZonedDateTime createdAt) {
        super(orderApproval, businessId, failureMessages, createdAt);
    }
}
