package com.gymcrm.api.refund.application;

import com.gymcrm.api.refund.domain.RefundType;

public record CreateRefundCancellationCommand(
        Long memberId,
        RefundType type,
        String reason,
        String processedBy
) {
}
