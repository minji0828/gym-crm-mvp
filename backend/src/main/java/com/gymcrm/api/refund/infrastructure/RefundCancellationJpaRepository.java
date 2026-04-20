package com.gymcrm.api.refund.infrastructure;

import com.gymcrm.api.refund.domain.RefundCancellation;
import com.gymcrm.api.refund.domain.RefundCancellationRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundCancellationJpaRepository
        extends JpaRepository<RefundCancellation, Long>, RefundCancellationRepository {
}
