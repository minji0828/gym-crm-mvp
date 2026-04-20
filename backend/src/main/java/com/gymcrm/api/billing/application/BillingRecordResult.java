package com.gymcrm.api.billing.application;

import com.gymcrm.api.billing.domain.BillingRecord;
import com.gymcrm.api.billing.domain.BillingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BillingRecordResult(
        Long id,
        String tenantId,
        Long memberId,
        BigDecimal amount,
        BillingStatus status,
        LocalDate dueDate,
        String updatedBy,
        LocalDateTime updatedAt
) {

    public static BillingRecordResult from(BillingRecord billingRecord) {
        return new BillingRecordResult(
                billingRecord.getId(),
                billingRecord.getTenantId(),
                billingRecord.getMemberId(),
                billingRecord.getAmount(),
                billingRecord.getStatus(),
                billingRecord.getDueDate(),
                billingRecord.getUpdatedBy(),
                billingRecord.getUpdatedAt()
        );
    }
}
