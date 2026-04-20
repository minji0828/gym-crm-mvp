package com.gymcrm.api.billing.domain;

import java.util.List;
import java.util.Optional;

public interface BillingRecordRepository {

    BillingRecord save(BillingRecord billingRecord);

    Optional<BillingRecord> findTopByTenantIdAndMemberIdOrderByDueDateDescUpdatedAtDesc(String tenantId, Long memberId);

    List<BillingRecord> findByTenantIdAndMemberIdOrderByDueDateDescUpdatedAtDesc(String tenantId, Long memberId);
}
