package com.gymcrm.api.refund.domain;

import java.util.List;

public interface RefundCancellationRepository {

    RefundCancellation save(RefundCancellation refundCancellation);

    List<RefundCancellation> findByTenantIdAndMemberIdOrderByProcessedAtDesc(String tenantId, Long memberId);
}
