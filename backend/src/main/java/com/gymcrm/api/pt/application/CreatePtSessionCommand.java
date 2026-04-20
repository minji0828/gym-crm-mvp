package com.gymcrm.api.pt.application;

import java.time.LocalDate;

public record CreatePtSessionCommand(
        Long ptPackageId,
        LocalDate sessionDate,
        String note,
        String handledBy
) {
}
