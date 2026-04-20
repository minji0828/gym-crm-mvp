package com.gymcrm.api.member.domain;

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
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "members")
public class Member implements TenantScoped {

    private static final long MAX_FREEZE_DAYS = 31;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(length = 30)
    private String emergencyContact;

    @Column(nullable = false, length = 100)
    private String membershipPlan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipStatus membershipStatus;

    @Column(nullable = false)
    private LocalDate membershipStartDate;

    @Column(nullable = false)
    private LocalDate membershipEndDate;

    private LocalDate freezeStartDate;

    private LocalDate freezeEndDate;

    @Column(length = 1000)
    private String memo;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Member() {
    }

    public Member(
            String tenantId,
            String name,
            String phone,
            String emergencyContact,
            String membershipPlan,
            MembershipStatus membershipStatus,
            LocalDate membershipStartDate,
            LocalDate membershipEndDate,
            LocalDate freezeStartDate,
            LocalDate freezeEndDate,
            String memo
    ) {
        this.tenantId = tenantId;
        this.name = name;
        this.phone = phone;
        this.emergencyContact = emergencyContact;
        this.membershipPlan = membershipPlan;
        this.membershipStatus = membershipStatus;
        this.membershipStartDate = membershipStartDate;
        this.membershipEndDate = membershipEndDate;
        this.freezeStartDate = freezeStartDate;
        this.freezeEndDate = freezeEndDate;
        this.memo = memo;
        validateFreezePolicy();
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        validateFreezePolicy();
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        validateFreezePolicy();
    }

    public boolean canCheckIn() {
        return membershipStatus == MembershipStatus.ACTIVE;
    }

    private void validateFreezePolicy() {
        boolean hasFreezeWindow = freezeStartDate != null || freezeEndDate != null;
        if (!hasFreezeWindow) {
            return;
        }

        if (freezeStartDate == null || freezeEndDate == null) {
            throw new IllegalArgumentException("정지 시작일과 종료일은 함께 입력해야 합니다.");
        }
        if (membershipStatus != MembershipStatus.FROZEN) {
            throw new IllegalArgumentException("정지 기간은 FROZEN 상태에서만 설정할 수 있습니다.");
        }
        if (freezeEndDate.isBefore(freezeStartDate)) {
            throw new IllegalArgumentException("정지 종료일은 시작일보다 빠를 수 없습니다.");
        }

        long frozenDays = Duration.between(
                freezeStartDate.atStartOfDay(),
                freezeEndDate.plusDays(1).atStartOfDay()
        ).toDays();
        if (frozenDays > MAX_FREEZE_DAYS) {
            throw new IllegalArgumentException("회원권 정지는 최대 1개월까지만 허용됩니다.");
        }
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getTenantId() {
        return tenantId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public String getMembershipPlan() {
        return membershipPlan;
    }

    public MembershipStatus getMembershipStatus() {
        return membershipStatus;
    }

    public LocalDate getMembershipStartDate() {
        return membershipStartDate;
    }

    public LocalDate getMembershipEndDate() {
        return membershipEndDate;
    }

    public LocalDate getFreezeStartDate() {
        return freezeStartDate;
    }

    public LocalDate getFreezeEndDate() {
        return freezeEndDate;
    }

    public String getMemo() {
        return memo;
    }

    public void updateMemo(String memo) {
        this.memo = memo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
