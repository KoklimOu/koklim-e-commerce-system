package kh.gov.mptc.koklim.ecommerce.customer.domain.exception;

import kh.gov.mptc.koklim.ecommerce.domain.exception.DomainException;

public class CustomerDomainException extends DomainException {

    public CustomerDomainException(String message, Throwable cause) {
        super(message, cause);
    }

    public CustomerDomainException(String message) {
        super(message);
    }
}
