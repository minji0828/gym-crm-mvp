package com.gymcrm.api.member.application;

import com.gymcrm.api.common.auth.StaffAccessService;
import com.gymcrm.api.common.tenant.TenantProvider;
import com.gymcrm.api.member.domain.Member;
import com.gymcrm.api.member.domain.MemberRepository;
import com.gymcrm.api.staff.domain.StaffRole;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final TenantProvider tenantProvider;
    private final StaffAccessService staffAccessService;

    public MemberService(
            MemberRepository memberRepository,
            TenantProvider tenantProvider,
            StaffAccessService staffAccessService
    ) {
        this.memberRepository = memberRepository;
        this.tenantProvider = tenantProvider;
        this.staffAccessService = staffAccessService;
    }

    @Transactional
    public MemberResult create(CreateMemberCommand command) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER, StaffRole.FRONT_DESK);
        String tenantId = tenantProvider.getCurrentTenantId();
        Member member = new Member(
                tenantId,
                command.name(),
                command.phone(),
                command.emergencyContact(),
                command.membershipPlan(),
                command.membershipStatus(),
                command.membershipStartDate(),
                command.membershipEndDate(),
                command.freezeStartDate(),
                command.freezeEndDate(),
                command.memo()
        );

        return MemberResult.from(memberRepository.save(member));
    }

    public MemberResult get(Long id) {
        staffAccessService.requireAnyRole(
                StaffRole.OWNER,
                StaffRole.MANAGER,
                StaffRole.FRONT_DESK,
                StaffRole.TRAINER
        );
        return memberRepository.findByTenantIdAndId(tenantProvider.getCurrentTenantId(), id)
                .map(MemberResult::from)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다. id=" + id));
    }

    public List<MemberResult> getAll() {
        staffAccessService.requireAnyRole(
                StaffRole.OWNER,
                StaffRole.MANAGER,
                StaffRole.FRONT_DESK,
                StaffRole.TRAINER
        );
        return memberRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantProvider.getCurrentTenantId())
                .stream()
                .map(MemberResult::from)
                .toList();
    }

    @Transactional
    public MemberResult updateMemo(UpdateMemberMemoCommand command) {
        staffAccessService.requireAnyRole(
                StaffRole.OWNER,
                StaffRole.MANAGER,
                StaffRole.FRONT_DESK,
                StaffRole.TRAINER
        );

        Member member = memberRepository.findByTenantIdAndId(tenantProvider.getCurrentTenantId(), command.memberId())
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다. id=" + command.memberId()));

        member.updateMemo(command.memo());
        return MemberResult.from(memberRepository.save(member));
    }
}
