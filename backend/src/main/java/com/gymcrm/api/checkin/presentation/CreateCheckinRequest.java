package com.gymcrm.api.checkin.presentation;

import com.gymcrm.api.checkin.application.CreateCheckinCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCheckinRequest(
        @NotNull Long memberId,
        @NotBlank String handledBy,
        String memo
) {

    CreateCheckinCommand toCommand() {
        return new CreateCheckinCommand(memberId, handledBy, memo);
    }
}
