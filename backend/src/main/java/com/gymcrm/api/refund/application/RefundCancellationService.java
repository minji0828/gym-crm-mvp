package com.gymcrm.api.refund.application;

import com.gymcrm.api.common.auth.StaffAccessService;
import com.gymcrm.api.common.tenant.TenantProvider;
import com.gymcrm.api.member.domain.MemberRepository;
import com.gymcrm.api.refund.domain.RefundCancellation;
import com.gymcrm.api.refund.domain.RefundCancellationRepository;
import com.gymcrm.api.staff.domain.StaffRole;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RefundCancellationService {

    private final RefundCancellationRepository refundCancellationRepository;
    private final MemberRepository memberRepository;
    private final TenantProvider tenantProvider;
    private final StaffAccessService staffAccessService;

    public RefundCancellationService(
            RefundCancellationRepository refundCancellationRepository,
            MemberRepository memberRepository,
            TenantProvider tenantProvider,
            StaffAccessService staffAccessService
    ) {
        this.refundCancellationRepository = refundCancellationRepository;
        this.memberRepository = memberRepository;
        this.tenantProvider = tenantProvider;
        this.staffAccessService = staffAccessService;
    }

    @Transactional
    public RefundCancellationResult create(CreateRefundCancellationCommand command) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER);
        String tenantId = tenantProvider.getCurrentTenantId();
        memberRepository.findByTenantIdAndId(tenantId, command.memberId())
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다. id=" + command.memberId()));

        RefundCancellation saved = refundCancellationRepository.save(
                new RefundCancellation(
                        tenantId,
                        command.memberId(),
                        command.type(),
                        command.reason(),
                        command.processedBy()
                )
        );
        return RefundCancellationResult.from(saved);
    }

    public List<RefundCancellationResult> getByMember(Long memberId) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER);
        return refundCancellationRepository.findByTenantIdAndMemberIdOrderByProcessedAtDesc(
                        tenantProvider.getCurrentTenantId(),
                        memberId
                )
                .stream()
                .map(RefundCancellationResult::from)
                .toList();
    }
}
