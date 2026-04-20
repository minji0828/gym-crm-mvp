package com.gymcrm.api.checkin.application;

import com.gymcrm.api.common.auth.StaffAccessService;
import com.gymcrm.api.common.tenant.TenantProvider;
import com.gymcrm.api.billing.domain.BillingRecordRepository;
import com.gymcrm.api.billing.domain.BillingStatus;
import com.gymcrm.api.checkin.domain.Checkin;
import com.gymcrm.api.checkin.domain.CheckinRepository;
import com.gymcrm.api.member.domain.Member;
import com.gymcrm.api.member.domain.MemberRepository;
import com.gymcrm.api.staff.domain.StaffRole;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CheckinService {

    private final CheckinRepository checkinRepository;
    private final MemberRepository memberRepository;
    private final BillingRecordRepository billingRecordRepository;
    private final TenantProvider tenantProvider;
    private final StaffAccessService staffAccessService;

    public CheckinService(
            CheckinRepository checkinRepository,
            MemberRepository memberRepository,
            BillingRecordRepository billingRecordRepository,
            TenantProvider tenantProvider,
            StaffAccessService staffAccessService
    ) {
        this.checkinRepository = checkinRepository;
        this.memberRepository = memberRepository;
        this.billingRecordRepository = billingRecordRepository;
        this.tenantProvider = tenantProvider;
        this.staffAccessService = staffAccessService;
    }

    @Transactional
    public CheckinResult create(CreateCheckinCommand command) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER, StaffRole.FRONT_DESK);
        String tenantId = tenantProvider.getCurrentTenantId();
        Member member = memberRepository.findByTenantIdAndId(tenantId, command.memberId())
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다. id=" + command.memberId()));

        if (!member.canCheckIn()) {
            throw new IllegalArgumentException("현재 회원 상태에서는 체크인할 수 없습니다.");
        }

        billingRecordRepository.findTopByTenantIdAndMemberIdOrderByDueDateDescUpdatedAtDesc(
                tenantId,
                command.memberId()
        )
                .ifPresent(record -> {
                    if (record.getStatus() == BillingStatus.OVERDUE) {
                        throw new IllegalArgumentException("연체 상태 회원은 체크인할 수 없습니다.");
                    }
                });

        Checkin checkin = new Checkin(tenantId, command.memberId(), command.handledBy(), command.memo());
        return CheckinResult.from(checkinRepository.save(checkin));
    }

    public List<CheckinResult> getByMember(Long memberId) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER, StaffRole.FRONT_DESK);
        return checkinRepository.findByTenantIdAndMemberIdOrderByCheckedInAtDesc(
                        tenantProvider.getCurrentTenantId(),
                        memberId
                )
                .stream()
                .map(CheckinResult::from)
                .toList();
    }
}
