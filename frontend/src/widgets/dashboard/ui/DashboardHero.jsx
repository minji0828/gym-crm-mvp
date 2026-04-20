import SurfaceCard from "../../../shared/ui/SurfaceCard";
import { SecondaryButton } from "../../../shared/ui/Button";

export default function DashboardHero({ usingFallback, error, currentGym, currentStaff, onLogout }) {
  return (
    <section className="top-summary">
      <div className="headline-panel">
        <div className="headline-topbar">
          <p className="headline-eyebrow">Gym CRM MVP</p>
          <SecondaryButton type="button" onClick={onLogout}>로그아웃</SecondaryButton>
        </div>
        <h1>토스 느낌으로 정리한 경량 헬스장 운영 대시보드</h1>
        <p className="headline-copy">
          회원 상태, 체크인, 환불·해지 이력, PT 흐름을 빠르게 확인할 수 있는 운영 화면입니다.
        </p>
        <div className="context-summary">
          <div className="context-pill">
            <strong>{currentGym?.name ?? "헬스장 로딩 중"}</strong>
            <span>{currentGym?.address ?? "주소 확인 중"}</span>
          </div>
          <div className="context-pill">
            <strong>{currentStaff?.name ?? "직원 로딩 중"}</strong>
            <span>{currentStaff?.role ?? "역할 확인 중"}</span>
          </div>
        </div>
        <div className="inline-policy-list">
          <span>정지 최대 1개월</span>
          <span>연체 체크인 차단</span>
          <span>환불/해지 이력 보관</span>
        </div>
        {usingFallback ? (
          <p className="fallback-banner">
            일부 API 응답을 받지 못해 제한된 정보만 표시 중입니다.
            {error ? ` ${error}` : ""}
          </p>
        ) : null}
      </div>

      <SurfaceCard className="focus-panel">
        <h2>오늘 운영 포인트</h2>
        <ul className="focus-list">
          <li>프런트 데스크가 한 번에 회원 상태를 확인할 수 있어야 합니다.</li>
          <li>결제 연체나 해지 상태는 UI에서 명확하게 구분해야 합니다.</li>
          <li>PT 잔여 횟수와 수업 기록은 회원 상세로 바로 이어져야 합니다.</li>
        </ul>
      </SurfaceCard>
    </section>
  );
}
