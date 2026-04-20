package com.gymcrm.api.common.auth;

import com.gymcrm.api.common.tenant.TenantProvider;
import com.gymcrm.api.staff.domain.Staff;
import com.gymcrm.api.staff.domain.StaffRepository;
import com.gymcrm.api.staff.domain.StaffRole;
import jakarta.persistence.EntityNotFoundException;
import java.util.Arrays;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class StaffAccessService {

    private final StaffRepository staffRepository;
    private final TenantProvider tenantProvider;

    public StaffAccessService(StaffRepository staffRepository, TenantProvider tenantProvider) {
        this.staffRepository = staffRepository;
        this.tenantProvider = tenantProvider;
    }

    public Staff requireCurrentStaff() {
        String tenantId = tenantProvider.getCurrentTenantId();
        String email = currentStaffEmail();
        return staffRepository.findByTenantIdAndEmail(tenantId, email)
                .orElseThrow(() -> new EntityNotFoundException("현재 staff를 찾을 수 없습니다. email=" + email));
    }

    public void requireAnyRole(StaffRole... allowedRoles) {
        Staff currentStaff = requireCurrentStaff();
        Set<StaffRole> allowedRoleSet = Set.copyOf(Arrays.asList(allowedRoles));
        if (!allowedRoleSet.contains(currentStaff.getRole())) {
            throw new ForbiddenOperationException("현재 역할에서는 이 작업을 수행할 수 없습니다.");
        }
    }

    public String currentStaffEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalArgumentException("인증 정보가 필요합니다.");
        }
        String email = jwt.getSubject();
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("staff 정보가 없는 토큰입니다.");
        }
        return email;
    }
}
