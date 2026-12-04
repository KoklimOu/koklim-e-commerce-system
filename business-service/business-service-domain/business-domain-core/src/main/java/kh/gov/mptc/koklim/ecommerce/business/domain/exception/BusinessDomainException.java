package kh.gov.mptc.koklim.ecommerce.business.domain.exception;

import kh.gov.mptc.koklim.ecommerce.domain.exception.DomainException;

public class BusinessDomainException extends DomainException {

    public BusinessDomainException(String message, Throwable cause) {
        super(message, cause);
    }

    public BusinessDomainException(String message) {
        super(message);
    }
}
