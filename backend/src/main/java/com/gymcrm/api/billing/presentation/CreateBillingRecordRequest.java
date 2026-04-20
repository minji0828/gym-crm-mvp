package com.gymcrm.api.billing.presentation;

import com.gymcrm.api.billing.application.CreateBillingRecordCommand;
import com.gymcrm.api.billing.domain.BillingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateBillingRecordRequest(
        @NotNull Long memberId,
        @NotNull BigDecimal amount,
        @NotNull BillingStatus status,
        @NotNull LocalDate dueDate,
        @NotBlank String updatedBy
) {

    CreateBillingRecordCommand toCommand() {
        return new CreateBillingRecordCommand(memberId, amount, status, dueDate, updatedBy);
    }
}
