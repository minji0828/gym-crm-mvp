package com.gymcrm.api.gym.application;

public record CreateGymCommand(
        String tenantId,
        String name,
        String phone,
        String address
) {
}
