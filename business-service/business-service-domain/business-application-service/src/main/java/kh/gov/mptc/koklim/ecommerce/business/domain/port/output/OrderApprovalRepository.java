package kh.gov.mptc.koklim.ecommerce.business.domain.port.output;

import kh.gov.mptc.koklim.ecommerce.business.domain.entity.OrderApproval;

public interface OrderApprovalRepository {

    OrderApproval save(OrderApproval orderApproval);

}
