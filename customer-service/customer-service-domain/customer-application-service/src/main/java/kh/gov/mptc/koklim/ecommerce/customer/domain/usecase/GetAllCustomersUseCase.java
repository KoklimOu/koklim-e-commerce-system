package kh.gov.mptc.koklim.ecommerce.customer.domain.usecase;

import kh.gov.mptc.koklim.ecommerce.core.PageResponse;
import kh.gov.mptc.koklim.ecommerce.customer.domain.dto.CustomerResult;
import kh.gov.mptc.koklim.ecommerce.customer.domain.dto.GetCustomersQuery;
import kh.gov.mptc.koklim.ecommerce.customer.domain.port.output.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetAllCustomersUseCase {

    private final CustomerRepository customerRepository;

    public PageResponse<CustomerResult> execute(GetCustomersQuery query) {
        log.info("Executing GetAllCustomersUseCase: {}", query);
        return customerRepository.findAll(query.page(), query.size());
    }
}
