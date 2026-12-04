package kh.gov.mptc.koklim.ecommerce.customer.domain.dto;

import java.util.UUID;

public record CreateCustomerCommand(
        String userId,
        UUID customerId,
        String username,
        String familyName,
        String givenName,
        String email,
        String phoneNumber
) {
}
