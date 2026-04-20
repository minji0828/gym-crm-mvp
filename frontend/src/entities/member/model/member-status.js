export function getMemberStatusSummary(member) {
  if (member.memo) {
    return member.memo;
  }

  if (member.canCheckIn) {
    return "체크인 가능한 회원";
  }

  return "운영 확인 필요";
}
