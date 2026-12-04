package kh.gov.mptc.koklim.ecommerce.business.domain.port.output;

import kh.gov.mptc.koklim.ecommerce.business.domain.entity.Business;

import java.util.Optional;

public interface BusinessRepository {

    Optional<Business> findBusinessInformation(Business business);

}
