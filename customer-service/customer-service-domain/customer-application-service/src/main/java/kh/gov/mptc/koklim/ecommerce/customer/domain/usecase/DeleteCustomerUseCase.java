package kh.gov.mptc.koklim.ecommerce.customer.domain.usecase;

import kh.gov.mptc.koklim.ecommerce.customer.domain.dto.DeleteCustomerCommand;
import kh.gov.mptc.koklim.ecommerce.customer.domain.port.output.CustomerRepository;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.CustomerId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeleteCustomerUseCase {

    private final CustomerRepository customerRepository;

    public void execute(DeleteCustomerCommand deleteCustomerCommand) {
        CustomerId customerId = new CustomerId(deleteCustomerCommand.customerId());
        customerRepository.deleteById(customerId);
    }

}
