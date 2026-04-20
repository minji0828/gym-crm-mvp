import { useEffect, useState } from "react";
import { fetchCurrentGym } from "../../../entities/gym/api/fetch-current-gym";
import { fetchMembers } from "../../../entities/member/api/fetch-members";
import { fetchCurrentStaff } from "../../../entities/staff/api/fetch-current-staff";
import { createMember } from "../../../features/member-create/api/create-member";
import { createCheckin } from "../../../features/member-checkin/api/create-checkin";

export function useDashboard(tenantId) {
  const [members, setMembers] = useState([]);
  const [selectedMember, setSelectedMember] = useState(null);
  const [currentGym, setCurrentGym] = useState(null);
  const [currentStaff, setCurrentStaff] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [usingFallback, setUsingFallback] = useState(false);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      setLoading(true);
      try {
        const [memberResult, gymResult, staffResult] = await Promise.allSettled([
          fetchMembers(),
          fetchCurrentGym(),
          fetchCurrentStaff(),
        ]);

        const nextMembers = memberResult.status === "fulfilled" ? memberResult.value : [];
        const nextGym = gymResult.status === "fulfilled"
          ? gymResult.value
          : {
              tenantId,
              name: "헬스장 정보 확인 필요",
              address: "현재 tenant 응답 없음",
            };
        const nextStaff = staffResult.status === "fulfilled" ? staffResult.value : null;
        const errors = [memberResult, gymResult, staffResult]
          .filter((result) => result.status === "rejected")
          .map((result) => result.reason?.message)
          .filter(Boolean);

        if (!cancelled) {
          setMembers(nextMembers);
          setSelectedMember((current) => {
            if (!nextMembers.length) {
              return null;
            }
            if (!current) {
              return nextMembers[0];
            }
            return nextMembers.find((member) => member.id === current.id) ?? nextMembers[0];
          });
          setCurrentGym(nextGym);
          setCurrentStaff(nextStaff);
          setUsingFallback(errors.length > 0);
          setError(errors.join(" / "));
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    load();
    return () => {
      cancelled = true;
    };
  }, [tenantId]);

  async function refreshMembers(selectedMemberId) {
    const nextMembers = await fetchMembers();
    setMembers(nextMembers);
    setSelectedMember(nextMembers.find((member) => member.id === selectedMemberId) ?? nextMembers[0] ?? null);
    setUsingFallback(false);
    setError("");
    return nextMembers;
  }

  async function addMember(payload) {
    const created = await createMember(payload);
    setMembers((current) => [created, ...current]);
    setSelectedMember(created);
    setUsingFallback(false);
    setError("");
    return created;
  }

  async function addCheckin(memberId, handledBy = "frontdesk", memo = "프런트 체크인") {
    const result = await createCheckin({
      memberId,
      handledBy,
      memo,
    });
    await refreshMembers(memberId);

    return result;
  }

  function replaceMember(updatedMember) {
    setMembers((current) =>
      current.map((member) => (member.id === updatedMember.id ? updatedMember : member)),
    );
    setSelectedMember((current) => (current?.id === updatedMember.id ? updatedMember : current));
  }

  return {
    members,
    selectedMember,
    setSelectedMember,
    currentGym,
    currentStaff,
    loading,
    error,
    usingFallback,
    addMember,
    addCheckin,
    replaceMember,
    refreshMembers,
  };
}
