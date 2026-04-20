package com.gymcrm.api.auth.infrastructure;

import com.gymcrm.api.auth.domain.RefreshTokenSession;
import com.gymcrm.api.auth.domain.RefreshTokenSessionRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenSessionJpaRepository
        extends JpaRepository<RefreshTokenSession, Long>, RefreshTokenSessionRepository {
}

