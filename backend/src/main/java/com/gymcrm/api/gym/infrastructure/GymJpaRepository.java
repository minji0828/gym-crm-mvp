package com.gymcrm.api.gym.infrastructure;

import com.gymcrm.api.gym.domain.Gym;
import com.gymcrm.api.gym.domain.GymRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GymJpaRepository extends JpaRepository<Gym, Long>, GymRepository {
}
