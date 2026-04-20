package com.gymcrm.api.pt.application;

import com.gymcrm.api.common.auth.StaffAccessService;
import com.gymcrm.api.common.tenant.TenantProvider;
import com.gymcrm.api.member.domain.MemberRepository;
import com.gymcrm.api.pt.domain.PtPackage;
import com.gymcrm.api.pt.domain.PtPackageRepository;
import com.gymcrm.api.pt.domain.PtSession;
import com.gymcrm.api.pt.domain.PtSessionRepository;
import com.gymcrm.api.staff.domain.StaffRole;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PtService {

    private final PtPackageRepository ptPackageRepository;
    private final PtSessionRepository ptSessionRepository;
    private final MemberRepository memberRepository;
    private final TenantProvider tenantProvider;
    private final StaffAccessService staffAccessService;

    public PtService(
            PtPackageRepository ptPackageRepository,
            PtSessionRepository ptSessionRepository,
            MemberRepository memberRepository,
            TenantProvider tenantProvider,
            StaffAccessService staffAccessService
    ) {
        this.ptPackageRepository = ptPackageRepository;
        this.ptSessionRepository = ptSessionRepository;
        this.memberRepository = memberRepository;
        this.tenantProvider = tenantProvider;
        this.staffAccessService = staffAccessService;
    }

    @Transactional
    public PtPackageResult createPackage(CreatePtPackageCommand command) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER);
        String tenantId = tenantProvider.getCurrentTenantId();
        memberRepository.findByTenantIdAndId(tenantId, command.memberId())
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다. id=" + command.memberId()));

        PtPackage ptPackage = new PtPackage(
                tenantId,
                command.memberId(),
                command.trainerName(),
                command.totalSessions(),
                command.remainingSessions(),
                command.expiresAt()
        );
        return PtPackageResult.from(ptPackageRepository.save(ptPackage));
    }

    public List<PtPackageResult> getPackagesByMember(Long memberId) {
        staffAccessService.requireAnyRole(
                StaffRole.OWNER,
                StaffRole.MANAGER,
                StaffRole.FRONT_DESK,
                StaffRole.TRAINER
        );
        return ptPackageRepository.findByTenantIdAndMemberIdOrderByCreatedAtDesc(
                        tenantProvider.getCurrentTenantId(),
                        memberId
                )
                .stream()
                .map(PtPackageResult::from)
                .toList();
    }

    @Transactional
    public PtSessionResult createSession(CreatePtSessionCommand command) {
        staffAccessService.requireAnyRole(StaffRole.OWNER, StaffRole.MANAGER, StaffRole.TRAINER);
        String tenantId = tenantProvider.getCurrentTenantId();
        PtPackage ptPackage = ptPackageRepository.findByTenantIdAndId(tenantId, command.ptPackageId())
                .orElseThrow(() -> new EntityNotFoundException("PT 패키지를 찾을 수 없습니다. id=" + command.ptPackageId()));

        ptPackage.consumeOneSession();
        PtSession ptSession = new PtSession(
                tenantId,
                command.ptPackageId(),
                command.sessionDate(),
                command.note(),
                command.handledBy()
        );

        ptPackageRepository.save(ptPackage);
        return PtSessionResult.from(ptSessionRepository.save(ptSession));
    }

    public List<PtSessionResult> getSessionsByPackage(Long ptPackageId) {
        staffAccessService.requireAnyRole(
                StaffRole.OWNER,
                StaffRole.MANAGER,
                StaffRole.FRONT_DESK,
                StaffRole.TRAINER
        );
        return ptSessionRepository.findByTenantIdAndPtPackageIdOrderBySessionDateDescCreatedAtDesc(
                        tenantProvider.getCurrentTenantId(),
                        ptPackageId
                )
                .stream()
                .map(PtSessionResult::from)
                .toList();
    }

    public List<PtSessionResult> getSessionsByMember(Long memberId) {
        staffAccessService.requireAnyRole(
                StaffRole.OWNER,
                StaffRole.MANAGER,
                StaffRole.FRONT_DESK,
                StaffRole.TRAINER
        );
        String tenantId = tenantProvider.getCurrentTenantId();
        List<Long> packageIds = ptPackageRepository.findByTenantIdAndMemberIdOrderByCreatedAtDesc(tenantId, memberId)
                .stream()
                .map(PtPackage::getId)
                .toList();

        if (packageIds.isEmpty()) {
            return List.of();
        }

        return ptSessionRepository.findByTenantIdAndPtPackageIdInOrderBySessionDateDescCreatedAtDesc(tenantId, packageIds)
                .stream()
                .map(PtSessionResult::from)
                .toList();
    }
}
