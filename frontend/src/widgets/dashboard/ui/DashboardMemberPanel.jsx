import { useMemo, useState } from "react";
import MemberList from "../../../entities/member/ui/MemberList";
import SurfaceCard from "../../../shared/ui/SurfaceCard";

export default function DashboardMemberPanel({
  members,
  loading,
  selectedMember,
  canCheckin,
  onSelectMember,
  onOpenMember,
  onCheckin,
}) {
  const [searchTerm, setSearchTerm] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");

  const filteredMembers = useMemo(() => {
    return members.filter((member) => {
      const matchesSearch = [member.name, member.phone, member.memo]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(searchTerm.trim().toLowerCase()));

      const matchesStatus = statusFilter === "ALL" || member.membershipStatus === statusFilter;
      return matchesSearch && matchesStatus;
    });
  }, [members, searchTerm, statusFilter]);

  return (
    <SurfaceCard className="member-panel">
      <div className="section-header">
        <div>
          <p className="section-label">회원 운영</p>
          <h2>회원 상태 요약</h2>
        </div>
        <span className="section-meta">체크인 정책 즉시 반영</span>
      </div>
      <div className="member-toolbar">
        <label className="field-label compact-field">
          검색
          <input
            type="search"
            value={searchTerm}
            onChange={(event) => setSearchTerm(event.target.value)}
            placeholder="이름, 연락처, 메모 검색"
          />
        </label>
        <label className="field-label compact-field">
          상태
          <select value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>
            <option value="ALL">전체</option>
            <option value="ACTIVE">ACTIVE</option>
            <option value="FROZEN">FROZEN</option>
            <option value="EXPIRED">EXPIRED</option>
            <option value="CANCELLED">CANCELLED</option>
          </select>
        </label>
      </div>
      {loading ? <p className="section-empty">회원 목록을 불러오는 중입니다.</p> : null}
      {!loading ? (
        <MemberList
          members={filteredMembers}
          selectedMemberId={selectedMember?.id}
          canCheckin={canCheckin}
          onSelectMember={onSelectMember}
          onOpenMember={onOpenMember}
          onCheckin={onCheckin}
        />
      ) : null}
    </SurfaceCard>
  );
}
