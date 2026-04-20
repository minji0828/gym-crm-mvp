package com.gymcrm.api.common.tenant;

import org.springframework.context.annotation.Primary;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Primary
@Component
public class SecurityTenantProvider implements TenantProvider {

    @Override
    public String getCurrentTenantId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalArgumentException("인증 정보가 필요합니다.");
        }
        String tenantId = jwt.getClaimAsString("tenantId");
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("tenant 정보가 없는 토큰입니다.");
        }
        return tenantId;
    }
}
