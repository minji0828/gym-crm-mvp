package com.gymcrm.api.staff.application;

import com.gymcrm.api.staff.domain.Staff;
import com.gymcrm.api.staff.domain.StaffRole;

public record StaffResult(
        Long id,
        String tenantId,
        String name,
        String email,
        StaffRole role
) {

    public static StaffResult from(Staff staff) {
        return new StaffResult(
                staff.getId(),
                staff.getTenantId(),
                staff.getName(),
                staff.getEmail(),
                staff.getRole()
        );
    }
}
