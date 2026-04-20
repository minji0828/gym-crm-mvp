package com.gymcrm.api.pt.application;

import com.gymcrm.api.pt.domain.PtPackage;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PtPackageResult(
        Long id,
        String tenantId,
        Long memberId,
        String trainerName,
        int totalSessions,
        int remainingSessions,
        LocalDate expiresAt,
        LocalDateTime createdAt
) {

    public static PtPackageResult from(PtPackage ptPackage) {
        return new PtPackageResult(
                ptPackage.getId(),
                ptPackage.getTenantId(),
                ptPackage.getMemberId(),
                ptPackage.getTrainerName(),
                ptPackage.getTotalSessions(),
                ptPackage.getRemainingSessions(),
                ptPackage.getExpiresAt(),
                ptPackage.getCreatedAt()
        );
    }
}
