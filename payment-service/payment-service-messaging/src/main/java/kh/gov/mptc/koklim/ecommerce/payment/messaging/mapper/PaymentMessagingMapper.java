package kh.gov.mptc.koklim.ecommerce.payment.messaging.mapper;

import kh.gov.mptc.koklim.ecommerce.payment.domain.dto.CreatePaymentCommand;
import kh.gov.mptc.koklim.ecommerce.payment.domain.event.PaymentCompletedEvent;
import kh.gov.mptc.koklim.ecommerce.payment.domain.event.PaymentEvent;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentRequestModel;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentResponseModel;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentStatus;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMessagingMapper {
    CreatePaymentCommand toCreatePaymentCommand(PaymentRequestModel paymentRequestModel);
    default PaymentResponseModel toPaymentResponseModel(PaymentEvent domainEvent) {
        return PaymentResponseModel.builder()
                .paymentId(domainEvent.getPayment().getId().value().toString())
                .orderId(domainEvent.getPayment().getOrderId().value().toString())
                .customerId(domainEvent.getPayment().getCustomerId().value().toString())
                .price(domainEvent.getPayment().getPrice().getAmount())
                .paymentStatus(PaymentStatus.valueOf(domainEvent.getPayment().getPaymentStatus().name()))
                .createdAt(domainEvent.getPayment().getCreatedAt().toInstant())
                .failureMessages(domainEvent.getFailureMessages())
                .build();
    }
}
