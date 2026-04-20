package com.gymcrm.api.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(
        name = "refresh_token_sessions",
        uniqueConstraints = @UniqueConstraint(name = "uk_refresh_token_sessions_token_id", columnNames = "token_id")
)
public class RefreshTokenSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String tokenId;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column
    private Instant revokedAt;

    @Column(length = 100)
    private String replacedByTokenId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected RefreshTokenSession() {
    }

    public RefreshTokenSession(String tenantId, String email, String tokenId, Instant expiresAt) {
        this.tenantId = tenantId;
        this.email = email;
        this.tokenId = tokenId;
        this.expiresAt = expiresAt;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired(Instant now) {
        return expiresAt.isBefore(now);
    }

    public void revoke(String nextTokenId) {
        this.revokedAt = Instant.now();
        this.replacedByTokenId = nextTokenId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getEmail() {
        return email;
    }

    public String getTokenId() {
        return tokenId;
    }
}

