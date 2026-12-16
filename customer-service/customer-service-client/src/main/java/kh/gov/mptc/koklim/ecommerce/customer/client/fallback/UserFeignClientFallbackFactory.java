package kh.gov.mptc.koklim.ecommerce.customer.client.fallback;

import feign.FeignException;
import kh.gov.mptc.koklim.ecommerce.customer.client.dto.UserResponse;
import kh.gov.mptc.koklim.ecommerce.customer.client.exception.UserNotFoundException;
import kh.gov.mptc.koklim.ecommerce.customer.client.exception.UserServiceUnavailableException;
import kh.gov.mptc.koklim.ecommerce.customer.client.feign.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * With feign.sentinel.enabled=true, Sentinel sends EVERY failed call here, a 404 included,
 * not only "service down". A plain {@code fallback} class can't see why the call failed,
 * so it reported every error as "unavailable". A fallback factory gets the cause, so it
 * can tell "the user doesn't exist" apart from "we couldn't reach user-service".
 * Sentinel rethrows what the fallback throws as is, so callers can catch these exceptions.
 */
@Component
@Slf4j
public class UserFeignClientFallbackFactory implements FallbackFactory<UserFeignClient> {

    @Override
    public UserFeignClient create(Throwable cause) {
        return new UserFeignClient() {
            @Override
            public UserResponse getById(String id) {
                // user-service answered: this user really doesn't exist.
                if (cause instanceof FeignException.NotFound) {
                    log.info("UserFeignClientFallbackFactory: getById: {} -> user not found", id);
                    throw new UserNotFoundException("User not found");
                }

                // Anything else (connection refused, timeout, 5xx, Sentinel flow/degrade block):
                // we have no answer about this user.
                log.warn("UserFeignClientFallbackFactory: getById: {} -> user-service call failed: {}", id, cause.toString());
                // 1. Get cache from Redis
                // 2. Require or verify (payment, user)
                throw new UserServiceUnavailableException("User service is unavailable now, please try again!");
            }
        };
    }

}
