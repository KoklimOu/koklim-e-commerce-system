package kh.gov.mptc.koklim.ecommerce.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan(basePackages = {"kh.gov.mptc.koklim.ecommerce.customer.persistence"})
@EnableJpaRepositories(basePackages = "kh.gov.mptc.koklim.ecommerce.customer.persistence")
@SpringBootApplication
@EnableFeignClients
@EnableCaching
public class CustomerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }
}
