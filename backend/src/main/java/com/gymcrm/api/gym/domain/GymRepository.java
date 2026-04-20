package com.gymcrm.api.gym.domain;

import java.util.List;
import java.util.Optional;

public interface GymRepository {

    Gym save(Gym gym);

    Optional<Gym> findByTenantId(String tenantId);

    List<Gym> findAllByOrderByNameAsc();
}
