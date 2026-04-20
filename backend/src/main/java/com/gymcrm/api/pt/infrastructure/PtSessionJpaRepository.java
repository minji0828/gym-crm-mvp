package com.gymcrm.api.pt.infrastructure;

import com.gymcrm.api.pt.domain.PtSession;
import com.gymcrm.api.pt.domain.PtSessionRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PtSessionJpaRepository extends JpaRepository<PtSession, Long>, PtSessionRepository {
}
