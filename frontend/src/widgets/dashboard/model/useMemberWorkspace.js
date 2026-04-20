import { useEffect, useMemo, useState } from "react";
import { fetchBillingRecords } from "../../../entities/billing/api/fetch-billing-records";
import { fetchCheckins } from "../../../entities/checkin/api/fetch-checkins";
import { fetchPtPackages } from "../../../entities/pt/api/fetch-pt-packages";
import { fetchPtSessions } from "../../../entities/pt/api/fetch-pt-sessions";
import { fetchRefundCancellations } from "../../../entities/refund/api/fetch-refund-cancellations";

const emptyWorkspace = {
  billingRecords: [],
  checkins: [],
  refunds: [],
  ptPackages: [],
  ptSessions: [],
};

async function safeFetch(enabled, requestFn) {
  if (!enabled) {
    return [];
  }

  try {
    return await requestFn();
  } catch (error) {
    if (error?.status === 403) {
      return [];
    }
    throw error;
  }
}

export function useMemberWorkspace(selectedMember, permissions) {
  const [reloadKey, setReloadKey] = useState(0);
  const [workspace, setWorkspace] = useState(emptyWorkspace);
  const [loading, setLoading] = useState(false);
  const [usingFallback, setUsingFallback] = useState(false);

  useEffect(() => {
    if (!selectedMember?.id) {
      return;
    }

    let cancelled = false;

    async function load() {
      setLoading(true);

      try {
        const [billingRecords, checkins, refunds, ptPackages, ptSessions] = await Promise.all([
          safeFetch(permissions.canViewBilling, () => fetchBillingRecords(selectedMember.id)),
          safeFetch(permissions.canCheckin, () => fetchCheckins(selectedMember.id)),
          safeFetch(permissions.canViewRefund, () => fetchRefundCancellations(selectedMember.id)),
          safeFetch(permissions.canViewPt, () => fetchPtPackages(selectedMember.id)),
          safeFetch(permissions.canViewPt, () => fetchPtSessions(selectedMember.id)),
        ]);

        if (!cancelled) {
          setWorkspace({ billingRecords, checkins, refunds, ptPackages, ptSessions });
          setUsingFallback(false);
        }
      } catch {
        if (!cancelled) {
          setWorkspace(emptyWorkspace);
          setUsingFallback(true);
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
  }, [
    permissions.canCheckin,
    permissions.canViewBilling,
    permissions.canViewPt,
    permissions.canViewRefund,
    reloadKey,
    selectedMember,
  ]);

  const alerts = useMemo(() => {
    if (!selectedMember) {
      return [];
    }

    const items = [];

    if (!selectedMember.canCheckIn) {
      items.push({
        id: "checkin-lock",
        title: "체크인 제한 회원",
        description: "상태 또는 결제 조건 확인이 필요합니다.",
        tone: "danger",
      });
    }

    if (
      permissions.canViewBilling &&
      workspace.billingRecords.some((record) => record.status === "OVERDUE" || record.status === "UNPAID")
    ) {
      items.push({
        id: "billing-followup",
        title: "결제 확인 필요",
        description: "청구 상태를 점검하고 후속 안내를 진행하세요.",
        tone: "warn",
      });
    }

    if (permissions.canViewPt && workspace.ptPackages.some((pkg) => pkg.remainingSessions <= 3)) {
      items.push({
        id: "pt-renewal",
        title: "PT 잔여 횟수 낮음",
        description: "재등록 제안 타이밍입니다.",
        tone: "info",
      });
    }

    return items;
  }, [permissions.canViewBilling, permissions.canViewPt, selectedMember, workspace]);

  return {
    workspace,
    alerts,
    loading,
    usingFallback,
    refreshWorkspace: () => setReloadKey((current) => current + 1),
  };
}
