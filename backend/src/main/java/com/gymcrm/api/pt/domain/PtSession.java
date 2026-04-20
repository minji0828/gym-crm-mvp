package com.gymcrm.api.pt.domain;

import com.gymcrm.api.common.tenant.TenantScoped;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pt_sessions")
public class PtSession implements TenantScoped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false)
    private Long ptPackageId;

    @Column(nullable = false)
    private LocalDate sessionDate;

    @Column(length = 1000)
    private String note;

    @Column(nullable = false, length = 100)
    private String handledBy;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected PtSession() {
    }

    public PtSession(String tenantId, Long ptPackageId, LocalDate sessionDate, String note, String handledBy) {
        this.tenantId = tenantId;
        this.ptPackageId = ptPackageId;
        this.sessionDate = sessionDate;
        this.note = note;
        this.handledBy = handledBy;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getTenantId() {
        return tenantId;
    }

    public Long getPtPackageId() {
        return ptPackageId;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public String getNote() {
        return note;
    }

    public String getHandledBy() {
        return handledBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
