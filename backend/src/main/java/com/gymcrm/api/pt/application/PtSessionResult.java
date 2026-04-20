package com.gymcrm.api.pt.application;

import com.gymcrm.api.pt.domain.PtSession;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PtSessionResult(
        Long id,
        String tenantId,
        Long ptPackageId,
        LocalDate sessionDate,
        String note,
        String handledBy,
        LocalDateTime createdAt
) {

    public static PtSessionResult from(PtSession ptSession) {
        return new PtSessionResult(
                ptSession.getId(),
                ptSession.getTenantId(),
                ptSession.getPtPackageId(),
                ptSession.getSessionDate(),
                ptSession.getNote(),
                ptSession.getHandledBy(),
                ptSession.getCreatedAt()
        );
    }
}
