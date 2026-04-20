import { getMemberStatusSummary } from "../model/member-status";
import { SecondaryButton } from "../../../shared/ui/Button";
import StatusBadge from "../../../shared/ui/StatusBadge";

export default function MemberList({
  members,
  selectedMemberId,
  canCheckin,
  onSelectMember,
  onOpenMember,
  onCheckin,
}) {
  if (!members.length) {
    return <p className="section-empty">조건에 맞는 회원이 없습니다.</p>;
  }

  return (
    <ul className="member-list">
      {members.map((member) => (
        <li
          key={member.id ?? member.name}
          className={`member-row ${selectedMemberId === member.id ? "selected" : ""}`.trim()}
          onClick={() => onSelectMember(member)}
        >
          <div className="member-info">
            <strong>{member.name}</strong>
            <p>{getMemberStatusSummary(member)}</p>
          </div>
          <div className="member-action-group">
            <StatusBadge status={member.membershipStatus} />
            <SecondaryButton
              type="button"
              onClick={(event) => {
                event.stopPropagation();
                onSelectMember(member);
                onOpenMember(member);
              }}
            >
              상세
            </SecondaryButton>
            <SecondaryButton
              type="button"
              onClick={(event) => {
                event.stopPropagation();
                onCheckin(member.id);
              }}
              disabled={!member.canCheckIn || !canCheckin}
            >
              체크인
            </SecondaryButton>
          </div>
        </li>
      ))}
    </ul>
  );
}
