import SurfaceCard from "../../../shared/ui/SurfaceCard";

export default function DashboardSidePanels({ currentStaff, permissions }) {
  return (
    <>
      <SurfaceCard>
        <div className="section-header compact">
          <div>
            <p className="section-label">운영 정책</p>
            <h2>체크 포인트</h2>
          </div>
        </div>
        <ul className="policy-list">
          <li>해지, 만료, 정지, 연체 상태는 체크인을 막습니다.</li>
          <li>정지 기간은 최대 1개월까지만 설정합니다.</li>
          <li>환불 및 해지 처리는 처리자와 시각을 남깁니다.</li>
        </ul>
      </SurfaceCard>

      <SurfaceCard>
        <div className="section-header compact">
          <div>
            <p className="section-label">현재 역할</p>
            <h2>{currentStaff?.role ?? "권한 확인 중"}</h2>
          </div>
        </div>
        <ul className="policy-list">
          <li>{permissions.canCreateMember ? "회원 등록 가능" : "회원 등록 권한 없음"}</li>
          <li>{permissions.canManageBilling ? "결제 입력 가능" : "결제 입력 권한 없음"}</li>
          <li>{permissions.canCreatePtPackage ? "PT 패키지 생성 가능" : "PT 패키지 생성 제한"}</li>
          <li>{permissions.canCreatePtSession ? "PT 세션 기록 가능" : "PT 세션 기록 권한 없음"}</li>
          <li>{permissions.canManageRefund ? "환불/해지 처리 가능" : "환불/해지 처리 권한 없음"}</li>
        </ul>
      </SurfaceCard>
    </>
  );
}
