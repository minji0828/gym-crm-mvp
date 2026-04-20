package com.gymcrm.api.member.presentation;

import com.gymcrm.api.member.application.CreateMemberCommand;
import com.gymcrm.api.member.domain.MembershipStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateMemberRequest(
        @NotBlank String name,
        @NotBlank String phone,
        String emergencyContact,
        @NotBlank String membershipPlan,
        @NotNull MembershipStatus membershipStatus,
        @NotNull LocalDate membershipStartDate,
        @NotNull LocalDate membershipEndDate,
        LocalDate freezeStartDate,
        LocalDate freezeEndDate,
        String memo
) {

    CreateMemberCommand toCommand() {
        return new CreateMemberCommand(
                name,
                phone,
                emergencyContact,
                membershipPlan,
                membershipStatus,
                membershipStartDate,
                membershipEndDate,
                freezeStartDate,
                freezeEndDate,
                memo
        );
    }
}
