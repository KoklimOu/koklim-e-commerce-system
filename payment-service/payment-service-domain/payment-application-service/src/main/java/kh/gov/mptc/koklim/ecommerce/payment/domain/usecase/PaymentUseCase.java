package kh.gov.mptc.koklim.ecommerce.payment.domain.usecase;

import kh.gov.mptc.koklim.ecommerce.payment.domain.dto.CreatePaymentCommand;
import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.input.message.PaymentRequestMessageListener;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@NoArgsConstructor
public class PaymentUseCase implements PaymentRequestMessageListener {
    @Override
    public void completePayment(CreatePaymentCommand createPaymentCommand) {
        log.info("start complete payment usecase");
    }

    @Override
    public void cancelPayment(CreatePaymentCommand cancelPaymentCommand) {
        log.info("start cancel payment usecase");
    }
}
