import SurfaceCard from "../../../shared/ui/SurfaceCard";

export default function DashboardAlertsPanel({ alerts }) {
  return (
    <SurfaceCard>
      <div className="section-header compact">
        <div>
          <p className="section-label">운영 알림</p>
          <h2>오늘 확인할 항목</h2>
        </div>
      </div>
      <ul className="alert-list">
        {alerts.map((alert) => (
          <li key={alert.id} className={`alert-item ${alert.tone}`}>
            <strong>{alert.title}</strong>
            <p>{alert.description}</p>
          </li>
        ))}
        {alerts.length === 0 ? <li className="alert-empty">현재 긴급 알림은 없습니다.</li> : null}
      </ul>
    </SurfaceCard>
  );
}
