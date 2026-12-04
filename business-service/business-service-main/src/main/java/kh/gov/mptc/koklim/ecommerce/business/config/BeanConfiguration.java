package kh.gov.mptc.koklim.ecommerce.business.config;

import kh.gov.mptc.koklim.ecommerce.business.domain.service.BusinessDomainService;
import kh.gov.mptc.koklim.ecommerce.business.domain.service.BusinessDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public BusinessDomainService businessDomainService() {
        return new BusinessDomainServiceImpl();
    }
}
