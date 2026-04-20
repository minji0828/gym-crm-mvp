package com.gymcrm.api.pt.application;

import java.time.LocalDate;

public record CreatePtPackageCommand(
        Long memberId,
        String trainerName,
        int totalSessions,
        int remainingSessions,
        LocalDate expiresAt
) {
}
