export function createMetrics(members) {
  return [
    { label: "총 회원", value: `${members.length}명`, caption: "현재 관리 중인 회원" },
    {
      label: "체크인 가능",
      value: `${members.filter((member) => member.canCheckIn).length}명`,
      caption: "활성 상태 회원",
    },
    {
      label: "확인 필요",
      value: `${members.filter((member) => !member.canCheckIn).length}명`,
      caption: "정지, 해지, 만료 포함",
    },
  ];
}
