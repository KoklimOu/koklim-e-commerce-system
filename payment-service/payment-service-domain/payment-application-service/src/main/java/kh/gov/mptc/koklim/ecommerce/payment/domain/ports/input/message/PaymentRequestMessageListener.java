package kh.gov.mptc.koklim.ecommerce.payment.domain.ports.input.message;

import kh.gov.mptc.koklim.ecommerce.payment.domain.dto.CreatePaymentCommand;

public interface PaymentRequestMessageListener {
    void completePayment(CreatePaymentCommand createPaymentCommand);
    void cancelPayment(CreatePaymentCommand cancelPaymentCommand);
}
