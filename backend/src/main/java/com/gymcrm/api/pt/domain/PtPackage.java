package com.gymcrm.api.pt.domain;

import com.gymcrm.api.common.tenant.TenantScoped;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pt_packages")
public class PtPackage implements TenantScoped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false, length = 100)
    private String trainerName;

    @Column(nullable = false)
    private int totalSessions;

    @Column(nullable = false)
    private int remainingSessions;

    @Column(nullable = false)
    private LocalDate expiresAt;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected PtPackage() {
    }

    public PtPackage(
            String tenantId,
            Long memberId,
            String trainerName,
            int totalSessions,
            int remainingSessions,
            LocalDate expiresAt
    ) {
        this.tenantId = tenantId;
        if (totalSessions <= 0) {
            throw new IllegalArgumentException("총 PT 횟수는 1회 이상이어야 합니다.");
        }
        if (remainingSessions < 0 || remainingSessions > totalSessions) {
            throw new IllegalArgumentException("잔여 PT 횟수는 0 이상 총 횟수 이하여야 합니다.");
        }
        this.memberId = memberId;
        this.trainerName = trainerName;
        this.totalSessions = totalSessions;
        this.remainingSessions = remainingSessions;
        this.expiresAt = expiresAt;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void consumeOneSession() {
        if (expiresAt.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("만료된 PT 패키지는 차감할 수 없습니다.");
        }
        if (remainingSessions <= 0) {
            throw new IllegalArgumentException("잔여 PT 횟수가 없습니다.");
        }
        this.remainingSessions -= 1;
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getTenantId() {
        return tenantId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public int getTotalSessions() {
        return totalSessions;
    }

    public int getRemainingSessions() {
        return remainingSessions;
    }

    public LocalDate getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
