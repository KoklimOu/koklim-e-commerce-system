package kh.gov.mptc.koklim.ecommerce.payment;

import kh.gov.mptc.koklim.ecommerce.payment.domain.PaymentDomainService;
import kh.gov.mptc.koklim.ecommerce.payment.domain.PaymentDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public PaymentDomainService paymentDomainService() {
        return new PaymentDomainServiceImpl();
    }
}
