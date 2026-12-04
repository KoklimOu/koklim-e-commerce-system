package kh.gov.mptc.koklim.ecommerce.customer.domain.port.output;

import kh.gov.mptc.koklim.ecommerce.core.PageResponse;
import kh.gov.mptc.koklim.ecommerce.customer.domain.dto.CustomerResult;
import kh.gov.mptc.koklim.ecommerce.customer.domain.entity.Customer;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.CustomerId;

import java.util.Optional;

public interface CustomerRepository {

    PageResponse<CustomerResult> findAll(int page, int size);

    CustomerResult save(Customer customer);

    Optional<Customer> findById(CustomerId customerId);

    Optional<CustomerResult> findByIdWithCache(CustomerId customerId);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    void deleteById(CustomerId customerId);

}
