import SurfaceCard from "../../../shared/ui/SurfaceCard";
import { PrimaryButton } from "../../../shared/ui/Button";

export default function DashboardCreateMemberPanel({ onOpenModal }) {
  return (
    <section className="content-grid single-column">
      <SurfaceCard>
        <div className="section-header compact">
          <div>
            <p className="section-label">회원 등록</p>
            <h2>신규 회원 추가</h2>
          </div>
          <span className="section-meta">백엔드 `/api/members` 연결</span>
        </div>
        <div className="cta-card-grid">
          <div className="cta-card">
            <strong>모달 기반 회원 등록</strong>
            <p>데스크 사용 흐름에 맞춰 입력을 짧게 끊고, 등록 후 바로 목록과 상세에 반영합니다.</p>
          </div>
          <div className="cta-card">
            <strong>운영 일관성</strong>
            <p>회원 생성은 항상 같은 모달 흐름을 사용해 결제, PT, 환불 처리와 패턴을 맞춥니다.</p>
          </div>
        </div>
        <div className="panel-actions">
          <PrimaryButton type="button" onClick={onOpenModal}>
            신규 회원 등록 열기
          </PrimaryButton>
        </div>
      </SurfaceCard>
    </section>
  );
}
