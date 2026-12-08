package kh.gov.mptc.koklim.ecommerce.order.messaging.mapper;

import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CancelOrderPaymentCommand;
import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CompleteOrderPaymentCommand;
import kh.gov.mptc.koklim.ecommerce.rocketmq.producer.model.PaymentResponseModel;
import org.mapstruct.Mapper;

// Maps the RocketMQ contract model (PaymentResponseModel) to order application commands.
// Field names match 1:1; MapStruct maps the two PaymentStatus enums by constant name.
@Mapper(componentModel = "spring")
public interface OrderMessagingMapper {

    CompleteOrderPaymentCommand paymentResponseModelToCompleteOrderPaymentCommand(
            PaymentResponseModel paymentResponseModel);

    CancelOrderPaymentCommand paymentResponseModelToCancelOrderPaymentCommand(
            PaymentResponseModel paymentResponseModel);
}
