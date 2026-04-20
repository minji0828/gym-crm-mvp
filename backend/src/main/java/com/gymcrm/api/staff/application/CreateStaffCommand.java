package com.gymcrm.api.staff.application;

import com.gymcrm.api.staff.domain.StaffRole;

public record CreateStaffCommand(
        String name,
        String email,
        String password,
        StaffRole role
) {
}
