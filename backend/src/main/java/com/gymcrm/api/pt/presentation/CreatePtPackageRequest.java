package com.gymcrm.api.pt.presentation;

import com.gymcrm.api.pt.application.CreatePtPackageCommand;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreatePtPackageRequest(
        @NotNull Long memberId,
        @NotBlank String trainerName,
        @Min(1) int totalSessions,
        @Min(0) int remainingSessions,
        @NotNull LocalDate expiresAt
) {

    CreatePtPackageCommand toCommand() {
        return new CreatePtPackageCommand(memberId, trainerName, totalSessions, remainingSessions, expiresAt);
    }
}
