package com.gymcrm.api.billing.infrastructure;

import com.gymcrm.api.billing.domain.BillingRecord;
import com.gymcrm.api.billing.domain.BillingRecordRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingRecordJpaRepository extends JpaRepository<BillingRecord, Long>, BillingRecordRepository {
}
