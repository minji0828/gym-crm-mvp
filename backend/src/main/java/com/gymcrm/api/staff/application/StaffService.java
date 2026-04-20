package com.gymcrm.api.staff.application;

import com.gymcrm.api.common.auth.StaffAccessService;
import com.gymcrm.api.common.tenant.TenantProvider;
import com.gymcrm.api.staff.domain.Staff;
import com.gymcrm.api.staff.domain.StaffRepository;
import com.gymcrm.api.staff.domain.StaffRole;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StaffService {

    public static final String STAFF_HEADER_NAME = "X-Staff-Email";
    private final StaffRepository staffRepository;
    private final TenantProvider tenantProvider;
    private final StaffAccessService staffAccessService;
    private final PasswordEncoder passwordEncoder;

    public StaffService(
            StaffRepository staffRepository,
            TenantProvider tenantProvider,
            StaffAccessService staffAccessService,
            PasswordEncoder passwordEncoder
    ) {
        this.staffRepository = staffRepository;
        this.tenantProvider = tenantProvider;
        this.staffAccessService = staffAccessService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public StaffResult create(CreateStaffCommand command) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER);
        String tenantId = tenantProvider.getCurrentTenantId();
        staffRepository.findByTenantIdAndEmail(tenantId, command.email())
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("같은 헬스장에 이미 등록된 staff 이메일입니다.");
                });

        Staff staff = new Staff(
                tenantId,
                command.name(),
                command.email(),
                passwordEncoder.encode(command.password()),
                command.role()
        );
        return StaffResult.from(staffRepository.save(staff));
    }

    public List<StaffResult> getAll() {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER);
        return staffRepository.findByTenantIdOrderByNameAsc(tenantProvider.getCurrentTenantId())
                .stream()
                .map(StaffResult::from)
                .toList();
    }

    public StaffResult getCurrent() {
        String tenantId = tenantProvider.getCurrentTenantId();
        String email = staffAccessService.currentStaffEmail();
        return staffRepository.findByTenantIdAndEmail(tenantId, email)
                .map(StaffResult::from)
                .orElseThrow(() -> new EntityNotFoundException("현재 staff를 찾을 수 없습니다. email=" + email));
    }
}
