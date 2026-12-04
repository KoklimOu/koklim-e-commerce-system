package kh.gov.mptc.koklim.ecommerce.payment.domain.exception;

import kh.gov.mptc.koklim.ecommerce.domain.exception.DomainException;

public class PaymentNotFoundException extends DomainException {

    public PaymentNotFoundException(String message) {
        super(message);
    }

    public PaymentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
