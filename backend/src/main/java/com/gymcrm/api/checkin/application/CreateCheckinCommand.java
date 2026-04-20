package com.gymcrm.api.checkin.application;

public record CreateCheckinCommand(
        Long memberId,
        String handledBy,
        String memo
) {
}
