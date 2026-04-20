package com.gymcrm.api.gym.presentation;

import com.gymcrm.api.gym.application.CreateGymCommand;
import jakarta.validation.constraints.NotBlank;

public record CreateGymRequest(
        @NotBlank String tenantId,
        @NotBlank String name,
        String phone,
        String address
) {

    CreateGymCommand toCommand() {
        return new CreateGymCommand(tenantId, name, phone, address);
    }
}
