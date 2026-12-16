package kh.gov.mptc.koklim.ecommerce.customer.domain.usecase;

import kh.gov.mptc.koklim.ecommerce.customer.client.dto.UserResponse;
import kh.gov.mptc.koklim.ecommerce.customer.client.exception.UserNotFoundException;
import kh.gov.mptc.koklim.ecommerce.customer.client.exception.UserServiceUnavailableException;
import kh.gov.mptc.koklim.ecommerce.customer.client.feign.UserFeignClient;
import kh.gov.mptc.koklim.ecommerce.customer.domain.dto.CreateCustomerCommand;
import kh.gov.mptc.koklim.ecommerce.customer.domain.dto.CreateCustomerResult;
import kh.gov.mptc.koklim.ecommerce.customer.domain.dto.CustomerResult;
import kh.gov.mptc.koklim.ecommerce.customer.domain.entity.Customer;
import kh.gov.mptc.koklim.ecommerce.customer.domain.event.CustomerCreatedEvent;
import kh.gov.mptc.koklim.ecommerce.customer.domain.exception.CustomerDomainException;
import kh.gov.mptc.koklim.ecommerce.customer.domain.mapper.CustomerDomainMapper;
import kh.gov.mptc.koklim.ecommerce.customer.domain.port.output.CustomerRepository;
import kh.gov.mptc.koklim.ecommerce.customer.domain.service.CustomerDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class CreateCustomerUseCase {

    private final CustomerDomainService customerDomainService; // business rules (from customer-domain-core)
    private final CustomerRepository customerRepository;
    private final CustomerDomainMapper customerDomainMapper;

    private final UserFeignClient userFeignClient;

    @Transactional
    public CreateCustomerResult execute(CreateCustomerCommand createCustomerCommand) {
        log.info("Execute CreateCustomerUseCase : {}", createCustomerCommand);

        // ACL - verify user with user-service
        // Sentinel routes every Feign failure through UserFeignClientFallbackFactory,
        // which turns it into one of these two exceptions (a raw FeignException never reaches here).
        try {
            UserResponse userResponse = userFeignClient.getById(createCustomerCommand.userId());
            log.info("User found: {}", userResponse);
        } catch (UserNotFoundException e) {
            throw new CustomerDomainException("User not found");
        } catch (UserServiceUnavailableException e) {
            throw new CustomerDomainException(e.getMessage());
        }

        if (customerRepository.existsByUsername(createCustomerCommand.username())) {
            throw new CustomerDomainException("Username already exists");
        }

        if (customerRepository.existsByEmail(createCustomerCommand.email())) {
            throw new CustomerDomainException("Email already exists");
        }

        Customer customer = customerDomainMapper.createCustomerCommandToCustomer(createCustomerCommand);
        CustomerCreatedEvent customerCreatedEvent = customerDomainService.validateAndInitiateCustomer(customer);
        CustomerResult savedCustomer = customerRepository.save(customer);

        if (savedCustomer == null) {
            log.error("Could not save customer with id: {}", createCustomerCommand.customerId());
            throw new CustomerDomainException("Could not save customer with id " + createCustomerCommand.customerId());
        }

        return new CreateCustomerResult(savedCustomer.id());
    }
}
