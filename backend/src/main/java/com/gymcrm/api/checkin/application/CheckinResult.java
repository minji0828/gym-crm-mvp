package com.gymcrm.api.checkin.application;

import com.gymcrm.api.checkin.domain.Checkin;
import java.time.LocalDateTime;

public record CheckinResult(
        Long id,
        String tenantId,
        Long memberId,
        LocalDateTime checkedInAt,
        String handledBy,
        String memo
) {

    public static CheckinResult from(Checkin checkin) {
        return new CheckinResult(
                checkin.getId(),
                checkin.getTenantId(),
                checkin.getMemberId(),
                checkin.getCheckedInAt(),
                checkin.getHandledBy(),
                checkin.getMemo()
        );
    }
}
