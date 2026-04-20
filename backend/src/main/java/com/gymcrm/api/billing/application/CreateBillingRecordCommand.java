package com.gymcrm.api.billing.application;

import com.gymcrm.api.billing.domain.BillingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateBillingRecordCommand(
        Long memberId,
        BigDecimal amount,
        BillingStatus status,
        LocalDate dueDate,
        String updatedBy
) {
}
