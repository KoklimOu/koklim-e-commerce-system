package kh.gov.mptc.koklim.ecommerce.payment.domain.mapper;

import kh.gov.mptc.koklim.ecommerce.payment.domain.dto.CreatePaymentCommand;
import kh.gov.mptc.koklim.ecommerce.payment.domain.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentDomainMapper {
    @Mapping(source = "orderId", target = "orderId.value")
    @Mapping(source = "customerId", target = "customerId.value")
    @Mapping(source = "price", target = "price.amount")
    @Mapping(source = "paymentId", target = "paymentId.value")
    Payment createPaymentCommandToPayment(CreatePaymentCommand createPaymentCommand);
}
