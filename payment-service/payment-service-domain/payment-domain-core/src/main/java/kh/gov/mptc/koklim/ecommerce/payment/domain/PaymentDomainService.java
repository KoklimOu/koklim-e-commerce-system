package kh.gov.mptc.koklim.ecommerce.payment.domain;

import kh.gov.mptc.koklim.ecommerce.payment.domain.entity.CreditEntry;
import kh.gov.mptc.koklim.ecommerce.payment.domain.entity.CreditHistory;
import kh.gov.mptc.koklim.ecommerce.payment.domain.entity.Payment;
import kh.gov.mptc.koklim.ecommerce.payment.domain.event.PaymentEvent;

import java.util.List;

public interface PaymentDomainService {

    PaymentEvent validateAndInitiatePayment(Payment payment,
                                            CreditEntry creditEntry,
                                            List<CreditHistory> creditHistories,
                                            List<String> failureMessages);

    PaymentEvent validateAndCancelPayment(Payment payment,
                                          CreditEntry creditEntry,
                                          List<CreditHistory> creditHistories,
                                          List<String> failureMessages);
}
