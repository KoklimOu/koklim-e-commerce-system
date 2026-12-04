package kh.gov.mptc.koklim.ecommerce.order.domain.dto;

public record CommandOrderAddress(
        String street,
        String postalCode,
        String city
) {
}
