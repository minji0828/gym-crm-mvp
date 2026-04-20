package com.gymcrm.api.checkin.domain;

import com.gymcrm.api.common.tenant.TenantScoped;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "checkins")
public class Checkin implements TenantScoped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private LocalDateTime checkedInAt;

    @Column(nullable = false, length = 100)
    private String handledBy;

    @Column(length = 500)
    private String memo;

    protected Checkin() {
    }

    public Checkin(String tenantId, Long memberId, String handledBy, String memo) {
        this.tenantId = tenantId;
        this.memberId = memberId;
        this.handledBy = handledBy;
        this.memo = memo;
    }

    @PrePersist
    void onCreate() {
        this.checkedInAt = LocalDateTime.now();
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

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public String getHandledBy() {
        return handledBy;
    }

    public String getMemo() {
        return memo;
    }
}
