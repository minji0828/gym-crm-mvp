package com.gymcrm.api.refund.application;

import com.gymcrm.api.refund.domain.RefundCancellation;
import com.gymcrm.api.refund.domain.RefundType;
import java.time.LocalDateTime;

public record RefundCancellationResult(
        Long id,
        String tenantId,
        Long memberId,
        RefundType type,
        String reason,
        LocalDateTime requestedAt,
        LocalDateTime processedAt,
        String processedBy
) {

    public static RefundCancellationResult from(RefundCancellation refundCancellation) {
        return new RefundCancellationResult(
                refundCancellation.getId(),
                refundCancellation.getTenantId(),
                refundCancellation.getMemberId(),
                refundCancellation.getType(),
                refundCancellation.getReason(),
                refundCancellation.getRequestedAt(),
                refundCancellation.getProcessedAt(),
                refundCancellation.getProcessedBy()
        );
    }
}
