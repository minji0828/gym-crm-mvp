const badgeThemeByStatus = {
  ACTIVE: "status-badge active",
  FROZEN: "status-badge frozen",
  EXPIRED: "status-badge expired",
  CANCELLED: "status-badge cancelled",
};

const labelByStatus = {
  ACTIVE: "활성",
  FROZEN: "정지",
  EXPIRED: "만료",
  CANCELLED: "해지",
};

export default function StatusBadge({ status }) {
  return (
    <span className={badgeThemeByStatus[status] ?? "status-badge active"}>
      {labelByStatus[status] ?? status}
    </span>
  );
}
