package kh.gov.mptc.koklim.ecommerce.user.service;

public interface KeycloakRoleService {

    void assignRoles(String userId, String roleNameWithDelimiter);

}
