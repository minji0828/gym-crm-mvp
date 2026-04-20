package com.gymcrm.api.refund.presentation;

import com.gymcrm.api.refund.application.CreateRefundCancellationCommand;
import com.gymcrm.api.refund.domain.RefundType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateRefundCancellationRequest(
        @NotNull Long memberId,
        @NotNull RefundType type,
        @NotBlank String reason,
        @NotBlank String processedBy
) {

    CreateRefundCancellationCommand toCommand() {
        return new CreateRefundCancellationCommand(memberId, type, reason, processedBy);
    }
}
