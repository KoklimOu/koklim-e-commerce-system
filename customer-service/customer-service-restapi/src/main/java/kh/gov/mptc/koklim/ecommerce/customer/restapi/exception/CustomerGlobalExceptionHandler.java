package kh.gov.mptc.koklim.ecommerce.customer.restapi.exception;

import kh.gov.mptc.koklim.ecommerce.customer.client.exception.UserNotFoundException;
import kh.gov.mptc.koklim.ecommerce.customer.client.exception.UserServiceUnavailableException;
import kh.gov.mptc.koklim.ecommerce.customer.domain.exception.CustomerDomainException;
import kh.gov.mptc.koklim.ecommerce.restapi.dto.RestApiErrorResponse;
import kh.gov.mptc.koklim.ecommerce.restapi.exception.GlobalExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CustomerGlobalExceptionHandler extends GlobalExceptionHandler {

    @ExceptionHandler(CustomerDomainException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public RestApiErrorResponse<?> handleCustomerDomainException(CustomerDomainException e) {
        return RestApiErrorResponse.builder()
                .code(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message(e.getMessage())
                .build();
    }

    // Raised by UserFeignClientFallbackFactory when an endpoint calls user-service directly
    // (e.g. GET /api/customers/check-user/{userId}). CreateCustomerUseCase wraps them in
    // CustomerDomainException first, so the create endpoint still answers via the handler above.
    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public RestApiErrorResponse<?> handleUserNotFoundException(UserNotFoundException e) {
        return RestApiErrorResponse.builder()
                .code(HttpStatus.NOT_FOUND.getReasonPhrase())
                .message(e.getMessage())
                .build();
    }

    @ExceptionHandler(UserServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public RestApiErrorResponse<?> handleUserServiceUnavailableException(UserServiceUnavailableException e) {
        return RestApiErrorResponse.builder()
                .code(HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase())
                .message(e.getMessage())
                .build();
    }
}
