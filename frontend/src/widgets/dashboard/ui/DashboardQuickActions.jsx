import SurfaceCard from "../../../shared/ui/SurfaceCard";
import { PrimaryButton, SecondaryButton } from "../../../shared/ui/Button";

export default function DashboardQuickActions({
  selectedMember,
  permissions,
  onCheckin,
  onOpenMember,
  onOpenCreateMember,
  onOpenBilling,
  onOpenPt,
  onOpenRefund,
}) {
  return (
    <SurfaceCard>
      <div className="section-header compact">
        <div>
          <p className="section-label">빠른 액션</p>
          <h2>데스크 운영 바로가기</h2>
        </div>
      </div>
      <div className="quick-action-grid">
        <PrimaryButton
          type="button"
          disabled={!selectedMember?.canCheckIn || !permissions.canCheckin}
          onClick={() => selectedMember?.id && onCheckin(selectedMember.id)}
        >
          선택 회원 체크인
        </PrimaryButton>
        <SecondaryButton type="button" onClick={() => selectedMember && onOpenMember()}>
          회원 상세 열기
        </SecondaryButton>
        {permissions.canManageBilling ? (
          <SecondaryButton type="button" onClick={onOpenBilling} disabled={!selectedMember}>
            결제 기록 추가
          </SecondaryButton>
        ) : null}
        {(permissions.canCreatePtPackage || permissions.canCreatePtSession) ? (
          <SecondaryButton type="button" onClick={onOpenPt} disabled={!selectedMember}>
            PT 관리
          </SecondaryButton>
        ) : null}
        {permissions.canManageRefund ? (
          <SecondaryButton type="button" onClick={onOpenRefund} disabled={!selectedMember}>
            환불/해지 처리
          </SecondaryButton>
        ) : null}
        {permissions.canCreateMember ? (
          <SecondaryButton type="button" onClick={onOpenCreateMember}>
            신규 회원 등록
          </SecondaryButton>
        ) : null}
      </div>
    </SurfaceCard>
  );
}
