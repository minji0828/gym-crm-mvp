package com.gymcrm.api.checkin.infrastructure;

import com.gymcrm.api.checkin.domain.Checkin;
import com.gymcrm.api.checkin.domain.CheckinRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckinJpaRepository extends JpaRepository<Checkin, Long>, CheckinRepository {
}
