package kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.repository;

import kh.gov.mptc.koklim.ecommerce.domain.valueobject.CustomerId;
import kh.gov.mptc.koklim.ecommerce.payment.domain.entity.CreditEntry;

import java.util.Optional;

public interface CreditEntryRepository {

    CreditEntry save(CreditEntry creditEntry);

    Optional<CreditEntry> findByCustomerId(CustomerId customerId);
}
