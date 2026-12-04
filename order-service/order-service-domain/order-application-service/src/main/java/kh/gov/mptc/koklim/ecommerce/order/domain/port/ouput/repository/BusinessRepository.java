package kh.gov.mptc.koklim.ecommerce.order.domain.port.ouput.repository;

import kh.gov.mptc.koklim.ecommerce.order.domain.entity.Business;

import java.util.Optional;

public interface BusinessRepository {

    Optional<Business> findBusiness(Business business);

}
