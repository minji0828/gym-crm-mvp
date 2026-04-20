package com.gymcrm.api.member.application;

import com.gymcrm.api.member.domain.MembershipStatus;
import java.time.LocalDate;

public record CreateMemberCommand(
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
}
