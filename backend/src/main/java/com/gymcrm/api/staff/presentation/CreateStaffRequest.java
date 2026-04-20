package com.gymcrm.api.staff.presentation;

import com.gymcrm.api.staff.application.CreateStaffCommand;
import com.gymcrm.api.staff.domain.StaffRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateStaffRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotNull StaffRole role
) {

    CreateStaffCommand toCommand() {
        return new CreateStaffCommand(name, email, password, role);
    }
}
