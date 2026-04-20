package com.gymcrm.api.refund.domain;

import com.gymcrm.api.common.tenant.TenantScoped;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "refund_cancellations")
public class RefundCancellation implements TenantScoped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RefundType type;

    @Column(nullable = false, length = 1000)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime requestedAt;

    @Column(nullable = false)
    private LocalDateTime processedAt;

    @Column(nullable = false, length = 100)
    private String processedBy;

    protected RefundCancellation() {
    }

    public RefundCancellation(String tenantId, Long memberId, RefundType type, String reason, String processedBy) {
        this.tenantId = tenantId;
        this.memberId = memberId;
        this.type = type;
        this.reason = reason;
        this.processedBy = processedBy;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.requestedAt = now;
        this.processedAt = now;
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

    public RefundType getType() {
        return type;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public String getProcessedBy() {
        return processedBy;
    }
}
