package kh.gov.mptc.koklim.ecommerce.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EnableJpaRepositories(basePackages = "kh.gov.mptc.koklim.ecommerce.payment.persistence")
@EntityScan(basePackages = "kh.gov.mptc.koklim.ecommerce.payment.persistence")
@SpringBootApplication(scanBasePackages = "kh.gov.mptc.koklim.ecommerce.payment.persistence")
public class PaymentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
