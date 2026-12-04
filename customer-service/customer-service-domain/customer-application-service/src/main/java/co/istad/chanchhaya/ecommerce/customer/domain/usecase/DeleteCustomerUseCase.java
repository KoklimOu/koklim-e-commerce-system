package co.istad.chanchhaya.ecommerce.customer.domain.usecase;

import co.istad.chanchhaya.ecommerce.customer.domain.dto.DeleteCustomerCommand;
import co.istad.chanchhaya.ecommerce.customer.domain.port.output.CustomerRepository;
import co.istad.chanchhaya.ecommerce.domain.valueobject.CustomerId;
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
