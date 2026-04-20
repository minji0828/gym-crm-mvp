import SurfaceCard from "../../../shared/ui/SurfaceCard";
import { formatCurrency, formatDate, formatDateOnly } from "../../../shared/lib/format";
import StatusBadge from "../../../shared/ui/StatusBadge";
import { PrimaryButton, SecondaryButton } from "../../../shared/ui/Button";

function SummaryItem({ label, value, helper }) {
  return (
    <div className="summary-item">
      <span>{label}</span>
      <strong>{value}</strong>
      {helper ? <p>{helper}</p> : null}
    </div>
  );
}

function SectionList({ items, renderItem, emptyText }) {
  if (!items.length) {
    return <p className="section-empty">{emptyText}</p>;
  }

  return <ul className="workspace-list">{items.map(renderItem)}</ul>;
}

export default function MemberWorkspace({
  member,
  workspace,
  loading,
  usingFallback,
  permissions,
  onOpenMemo,
  onOpenCheckin,
  onOpenBilling,
  onOpenPt,
  onOpenRefund,
}) {
  if (!member) {
    return null;
  }

  const latestBilling = workspace.billingRecords[0];
  const latestPtPackage = workspace.ptPackages[0];
  const latestCheckin = workspace.checkins[0];

  return (
    <section className="content-grid member-workspace-grid">
      <SurfaceCard className="workspace-summary">
        <div className="member-workspace-header">
          <div>
            <p className="section-label">회원 워크스페이스</p>
            <h2>{member.name}</h2>
            <p className="member-subcopy">{member.phone || "연락처 미등록"}</p>
          </div>
          <StatusBadge status={member.membershipStatus} />
        </div>

        <div className="summary-grid">
          <SummaryItem
            label="최근 결제"
            value={!permissions.canViewBilling ? "권한 없음" : latestBilling ? formatCurrency(latestBilling.amount) : "-"}
            helper={
              !permissions.canViewBilling
                ? "결제 조회 권한이 없습니다."
                : latestBilling
                  ? `${latestBilling.status} · ${formatDateOnly(latestBilling.dueDate)}`
                  : "기록 없음"
            }
          />
          <SummaryItem
            label="PT 잔여"
            value={!permissions.canViewPt ? "권한 없음" : latestPtPackage ? `${latestPtPackage.remainingSessions}회` : "-"}
            helper={
              !permissions.canViewPt
                ? "PT 조회 권한이 없습니다."
                : latestPtPackage
                  ? `만료 ${formatDateOnly(latestPtPackage.expiresAt)}`
                  : "패키지 없음"
            }
          />
          <SummaryItem
            label="최근 체크인"
            value={!permissions.canCheckin ? "권한 없음" : latestCheckin ? formatDate(latestCheckin.checkedInAt) : "-"}
            helper={
              !permissions.canCheckin
                ? "체크인 조회 권한이 없습니다."
                : latestCheckin
                  ? latestCheckin.handledBy
                  : "기록 없음"
            }
          />
        </div>

        <div className="workspace-action-row">
          {permissions.canEditMemberMemo ? (
            <SecondaryButton type="button" onClick={onOpenMemo}>
              메모 수정
            </SecondaryButton>
          ) : null}
          {permissions.canCheckin ? (
            <PrimaryButton type="button" onClick={onOpenCheckin} disabled={!member.canCheckIn}>
              체크인 입력
            </PrimaryButton>
          ) : null}
          {permissions.canManageBilling ? (
            <SecondaryButton type="button" onClick={onOpenBilling}>
              결제 입력
            </SecondaryButton>
          ) : null}
          {(permissions.canCreatePtPackage || permissions.canCreatePtSession) ? (
            <SecondaryButton type="button" onClick={onOpenPt}>
              PT 관리
            </SecondaryButton>
          ) : null}
          {permissions.canManageRefund ? (
            <SecondaryButton type="button" onClick={onOpenRefund}>
              환불/해지
            </SecondaryButton>
          ) : null}
        </div>

        <div className="workspace-note-card">
          <p className="section-label">기본 메모</p>
          <p>{member.memo || "운영 메모가 없습니다."}</p>
        </div>

        {usingFallback ? (
          <p className="fallback-inline">일부 상세 데이터를 불러오지 못했습니다. 권한 또는 서버 상태를 확인하세요.</p>
        ) : null}
      </SurfaceCard>

      <div className="workspace-stack">
        {permissions.canCheckin ? (
          <SurfaceCard>
            <div className="section-header compact">
              <div>
                <p className="section-label">체크인 이력</p>
                <h2>최근 방문</h2>
              </div>
            </div>
            {loading ? <p className="section-empty">이력을 불러오는 중입니다.</p> : null}
            {!loading ? (
              <SectionList
                items={workspace.checkins}
                emptyText="체크인 이력이 없습니다."
                renderItem={(item) => (
                  <li key={item.id} className="workspace-row">
                    <strong>{formatDate(item.checkedInAt)}</strong>
                    <p>{item.memo || "메모 없음"}</p>
                  </li>
                )}
              />
            ) : null}
          </SurfaceCard>
        ) : null}

        {permissions.canViewBilling || permissions.canViewRefund ? (
          <SurfaceCard>
            <div className="section-header compact">
              <div>
                <p className="section-label">결제 및 환불</p>
                <h2>청구 상태</h2>
              </div>
            </div>
            {permissions.canViewBilling ? (
              <SectionList
                items={workspace.billingRecords}
                emptyText="결제 기록이 없습니다."
                renderItem={(item) => (
                  <li key={item.id} className="workspace-row">
                    <strong>{formatCurrency(item.amount)}</strong>
                    <p>{item.status} · {formatDateOnly(item.dueDate)}</p>
                  </li>
                )}
              />
            ) : null}
            {permissions.canViewRefund ? (
              <SectionList
                items={workspace.refunds}
                emptyText="환불/해지 이력이 없습니다."
                renderItem={(item) => (
                  <li key={item.id} className="workspace-row">
                    <strong>{item.type}</strong>
                    <p>{item.reason} · {formatDate(item.processedAt)}</p>
                  </li>
                )}
              />
            ) : null}
          </SurfaceCard>
        ) : null}

        {permissions.canViewPt ? (
          <SurfaceCard>
            <div className="section-header compact">
              <div>
                <p className="section-label">PT 패키지</p>
                <h2>수업 운영</h2>
              </div>
            </div>
            <SectionList
              items={workspace.ptPackages}
              emptyText="PT 패키지가 없습니다."
              renderItem={(item) => (
                <li key={item.id} className="workspace-row">
                  <strong>{item.trainerName}</strong>
                  <p>잔여 {item.remainingSessions} / 총 {item.totalSessions} · 만료 {formatDateOnly(item.expiresAt)}</p>
                </li>
              )}
            />
            <SectionList
              items={workspace.ptSessions}
              emptyText="PT 세션 이력이 없습니다."
              renderItem={(item) => (
                <li key={item.id} className="workspace-row">
                  <strong>{formatDateOnly(item.sessionDate)}</strong>
                  <p>{item.note || "수업 메모 없음"} · {item.handledBy}</p>
                </li>
              )}
            />
          </SurfaceCard>
        ) : null}
      </div>
    </section>
  );
}
