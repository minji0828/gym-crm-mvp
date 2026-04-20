package com.gymcrm.api.billing.domain;

import com.gymcrm.api.common.tenant.TenantScoped;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "billing_records")
public class BillingRecord implements TenantScoped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BillingStatus status;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false, length = 100)
    private String updatedBy;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected BillingRecord() {
    }

    public BillingRecord(
            String tenantId,
            Long memberId,
            BigDecimal amount,
            BillingStatus status,
            LocalDate dueDate,
            String updatedBy
    ) {
        this.tenantId = tenantId;
        this.memberId = memberId;
        this.amount = amount;
        this.status = status;
        this.dueDate = dueDate;
        this.updatedBy = updatedBy;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        this.updatedAt = LocalDateTime.now();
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

    public BigDecimal getAmount() {
        return amount;
    }

    public BillingStatus getStatus() {
        return status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
