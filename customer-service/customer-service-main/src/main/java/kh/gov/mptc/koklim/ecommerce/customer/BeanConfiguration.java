package kh.gov.mptc.koklim.ecommerce.customer;

import kh.gov.mptc.koklim.ecommerce.customer.domain.service.CustomerDomainService;
import kh.gov.mptc.koklim.ecommerce.customer.domain.service.CustomerDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// How to configure bean
// 1. Annotation based
// 2. Java based (method)
@Configuration
public class BeanConfiguration {

    @Bean
    public CustomerDomainService customerDomainService() {
        return new CustomerDomainServiceImpl();
    }

}
