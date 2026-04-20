package com.gymcrm.api.gym.application;

import com.gymcrm.api.gym.domain.Gym;

public record GymResult(
        Long id,
        String tenantId,
        String name,
        String phone,
        String address
) {

    public static GymResult from(Gym gym) {
        return new GymResult(gym.getId(), gym.getTenantId(), gym.getName(), gym.getPhone(), gym.getAddress());
    }
}
