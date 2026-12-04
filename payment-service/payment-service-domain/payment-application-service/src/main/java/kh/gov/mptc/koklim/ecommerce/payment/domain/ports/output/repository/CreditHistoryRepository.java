package kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.repository;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.CustomerId;
import kh.gov.mptc.koklim.ecommerce.payment.domain.entity.CreditHistory;

import java.util.List;
import java.util.Optional;

public interface CreditHistoryRepository {

    CreditHistory save(CreditHistory creditHistory);

    Optional<List<CreditHistory>> findByCustomerId(CustomerId customerId);
}
