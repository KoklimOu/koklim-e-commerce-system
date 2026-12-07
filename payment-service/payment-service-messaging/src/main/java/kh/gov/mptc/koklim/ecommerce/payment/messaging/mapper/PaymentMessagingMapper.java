package kh.gov.mptc.koklim.ecommerce.payment.messaging.mapper;

import kh.gov.mptc.koklim.ecommerce.payment.domain.dto.CreatePaymentCommand;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentRequestModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMessagingMapper {
    CreatePaymentCommand toCreatePaymentCommand(PaymentRequestModel paymentRequestModel);
}
