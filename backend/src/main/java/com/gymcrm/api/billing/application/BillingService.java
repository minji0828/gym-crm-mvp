package com.gymcrm.api.billing.application;

import com.gymcrm.api.common.auth.StaffAccessService;
import com.gymcrm.api.common.tenant.TenantProvider;
import com.gymcrm.api.billing.domain.BillingRecord;
import com.gymcrm.api.billing.domain.BillingRecordRepository;
import com.gymcrm.api.member.domain.MemberRepository;
import com.gymcrm.api.staff.domain.StaffRole;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BillingService {

    private final BillingRecordRepository billingRecordRepository;
    private final MemberRepository memberRepository;
    private final TenantProvider tenantProvider;
    private final StaffAccessService staffAccessService;

    public BillingService(
            BillingRecordRepository billingRecordRepository,
            MemberRepository memberRepository,
            TenantProvider tenantProvider,
            StaffAccessService staffAccessService
    ) {
        this.billingRecordRepository = billingRecordRepository;
        this.memberRepository = memberRepository;
        this.tenantProvider = tenantProvider;
        this.staffAccessService = staffAccessService;
    }

    @Transactional
    public BillingRecordResult create(CreateBillingRecordCommand command) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER, StaffRole.FRONT_DESK);
        String tenantId = tenantProvider.getCurrentTenantId();
        memberRepository.findByTenantIdAndId(tenantId, command.memberId())
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다. id=" + command.memberId()));

        BillingRecord billingRecord = new BillingRecord(
                tenantId,
                command.memberId(),
                command.amount(),
                command.status(),
                command.dueDate(),
                command.updatedBy()
        );
        return BillingRecordResult.from(billingRecordRepository.save(billingRecord));
    }

    public List<BillingRecordResult> getByMember(Long memberId) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER, StaffRole.FRONT_DESK);
        return billingRecordRepository.findByTenantIdAndMemberIdOrderByDueDateDescUpdatedAtDesc(
                        tenantProvider.getCurrentTenantId(),
                        memberId
                )
                .stream()
                .map(BillingRecordResult::from)
                .toList();
    }
}
