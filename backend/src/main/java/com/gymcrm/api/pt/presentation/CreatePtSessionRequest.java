package com.gymcrm.api.pt.presentation;

import com.gymcrm.api.pt.application.CreatePtSessionCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreatePtSessionRequest(
        @NotNull Long ptPackageId,
        @NotNull LocalDate sessionDate,
        String note,
        @NotBlank String handledBy
) {

    CreatePtSessionCommand toCommand() {
        return new CreatePtSessionCommand(ptPackageId, sessionDate, note, handledBy);
    }
}
