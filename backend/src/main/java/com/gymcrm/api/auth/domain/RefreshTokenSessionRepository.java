package com.gymcrm.api.auth.domain;

import java.util.Optional;

public interface RefreshTokenSessionRepository {

    RefreshTokenSession save(RefreshTokenSession refreshTokenSession);

    Optional<RefreshTokenSession> findByTokenId(String tokenId);
}

