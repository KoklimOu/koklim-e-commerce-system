package kh.gov.mptc.koklim.ecommerce.customer.domain.usecase;

import kh.gov.mptc.koklim.ecommerce.customer.domain.dto.CustomerResult;
import kh.gov.mptc.koklim.ecommerce.customer.domain.entity.Customer;
import kh.gov.mptc.koklim.ecommerce.customer.domain.exception.CustomerDomainException;
import kh.gov.mptc.koklim.ecommerce.customer.domain.mapper.CustomerDomainMapper;
import kh.gov.mptc.koklim.ecommerce.customer.domain.port.output.CustomerRepository;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.CustomerId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetCustomerByIdUseCase {

    private final CustomerRepository customerRepository;
    private final CustomerDomainMapper customerDomainMapper;

    public CustomerResult execute(UUID id) {
        return customerRepository.findByIdWithCache(new CustomerId(id))
                .orElseThrow(() -> new CustomerDomainException("Customer not found"));
    }

}
