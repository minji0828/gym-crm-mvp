package com.gymcrm.api.member.application;

import com.gymcrm.api.member.domain.Member;
import com.gymcrm.api.member.domain.MembershipStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MemberResult(
        Long id,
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
        String memo,
        boolean canCheckIn,
        LocalDateTime createdAt
) {

    public static MemberResult from(Member member) {
        return new MemberResult(
                member.getId(),
                member.getTenantId(),
                member.getName(),
                member.getPhone(),
                member.getEmergencyContact(),
                member.getMembershipPlan(),
                member.getMembershipStatus(),
                member.getMembershipStartDate(),
                member.getMembershipEndDate(),
                member.getFreezeStartDate(),
                member.getFreezeEndDate(),
                member.getMemo(),
                member.canCheckIn(),
                member.getCreatedAt()
        );
    }
}
