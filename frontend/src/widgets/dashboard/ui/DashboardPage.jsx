import { useState } from "react";
import { useAuth } from "../../../app/providers/AuthProvider";
import { useTenant } from "../../../app/providers/TenantProvider";
import { updateMemberMemo } from "../../../features/member-memo-update/api/update-member-memo";
import MemberMemoForm from "../../../features/member-memo-update/ui/MemberMemoForm";
import { createBillingRecord } from "../../../features/billing-create/api/create-billing-record";
import BillingRecordForm from "../../../features/billing-create/ui/BillingRecordForm";
import CheckinForm from "../../../features/member-checkin/ui/CheckinForm";
import MemberCreateForm from "../../../features/member-create/ui/MemberCreateForm";
import { createPtPackage } from "../../../features/pt-create/api/create-pt-package";
import { createPtSession } from "../../../features/pt-create/api/create-pt-session";
import PtManagementForm from "../../../features/pt-create/ui/PtManagementForm";
import { createRefundCancellation } from "../../../features/refund-create/api/create-refund-cancellation";
import RefundCancellationForm from "../../../features/refund-create/ui/RefundCancellationForm";
import { getStaffPermissions } from "../../../shared/lib/staff-permissions";
import Modal from "../../../shared/ui/Modal";
import { createMetrics } from "../model/create-metrics";
import { useDashboard } from "../model/useDashboard";
import { useMemberWorkspace } from "../model/useMemberWorkspace";
import DashboardAlertsPanel from "./DashboardAlertsPanel";
import DashboardCreateMemberPanel from "./DashboardCreateMemberPanel";
import DashboardHero from "./DashboardHero";
import DashboardMemberPanel from "./DashboardMemberPanel";
import DashboardMetrics from "./DashboardMetrics";
import DashboardQuickActions from "./DashboardQuickActions";
import DashboardSidePanels from "./DashboardSidePanels";
import MemberWorkspace from "./MemberWorkspace";

export default function DashboardPage() {
  const [memberModalOpen, setMemberModalOpen] = useState(false);
  const [createModalOpen, setCreateModalOpen] = useState(false);
  const [memoModalOpen, setMemoModalOpen] = useState(false);
  const [checkinModalOpen, setCheckinModalOpen] = useState(false);
  const [billingModalOpen, setBillingModalOpen] = useState(false);
  const [ptModalOpen, setPtModalOpen] = useState(false);
  const [refundModalOpen, setRefundModalOpen] = useState(false);

  const { tenantId } = useTenant();
  const { staff: authenticatedStaff, logout } = useAuth();
  const {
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
  } = useDashboard(tenantId);
  const resolvedStaff = currentStaff ?? authenticatedStaff;
  const actingStaffEmail = resolvedStaff?.email ?? "";
  const permissions = getStaffPermissions(resolvedStaff?.role);
  const memberWorkspace = useMemberWorkspace(selectedMember, permissions);
  const metrics = createMetrics(members);

  return (
    <main className="dashboard-shell">
      <DashboardHero
        usingFallback={usingFallback}
        error={error}
        currentGym={currentGym}
        currentStaff={resolvedStaff}
        onLogout={logout}
      />
      <DashboardMetrics metrics={metrics} />

      <section className="content-grid">
        <DashboardMemberPanel
          members={members}
          loading={loading}
          selectedMember={selectedMember}
          canCheckin={permissions.canCheckin}
          onSelectMember={setSelectedMember}
          onOpenMember={() => setMemberModalOpen(true)}
          onCheckin={(memberId) => addCheckin(memberId, actingStaffEmail)}
        />
        <div className="side-stack">
          <DashboardAlertsPanel alerts={memberWorkspace.alerts} />
          <DashboardQuickActions
            selectedMember={selectedMember}
            permissions={permissions}
            onCheckin={(memberId) => addCheckin(memberId, actingStaffEmail)}
            onOpenMember={() => setMemberModalOpen(true)}
            onOpenCreateMember={() => setCreateModalOpen(true)}
            onOpenBilling={() => setBillingModalOpen(true)}
            onOpenPt={() => setPtModalOpen(true)}
            onOpenRefund={() => setRefundModalOpen(true)}
          />
          <DashboardSidePanels currentStaff={resolvedStaff} permissions={permissions} />
        </div>
      </section>

      {permissions.canCreateMember ? (
        <DashboardCreateMemberPanel onOpenModal={() => setCreateModalOpen(true)} />
      ) : null}

      <Modal
        open={memberModalOpen}
        title="회원 상세"
        description={selectedMember ? `${selectedMember.name} 운영 워크스페이스` : "회원 상세"}
        onClose={() => setMemberModalOpen(false)}
      >
        <MemberWorkspace
          member={selectedMember}
          workspace={memberWorkspace.workspace}
          loading={memberWorkspace.loading}
          usingFallback={memberWorkspace.usingFallback}
          permissions={permissions}
          onOpenMemo={() => setMemoModalOpen(true)}
          onOpenCheckin={() => setCheckinModalOpen(true)}
          onOpenBilling={() => setBillingModalOpen(true)}
          onOpenPt={() => setPtModalOpen(true)}
          onOpenRefund={() => setRefundModalOpen(true)}
        />
      </Modal>

      {permissions.canCreateMember ? (
        <Modal
          open={createModalOpen}
          title="신규 회원 등록"
          description="프런트 데스크 빠른 등록"
          onClose={() => setCreateModalOpen(false)}
        >
          <MemberCreateForm
            onSubmit={async (payload) => {
              await addMember(payload);
              setCreateModalOpen(false);
            }}
          />
        </Modal>
      ) : null}

      <Modal
        open={memoModalOpen}
        title="회원 메모 수정"
        description={selectedMember ? `${selectedMember.name} 운영 메모` : "회원 메모"}
        onClose={() => setMemoModalOpen(false)}
      >
        {selectedMember ? (
          <MemberMemoForm
            initialMemo={selectedMember.memo ?? ""}
            onSubmit={async (memo) => {
              const updatedMember = await updateMemberMemo(selectedMember.id, memo);
              replaceMember(updatedMember);
              setMemoModalOpen(false);
            }}
          />
        ) : null}
      </Modal>

      <Modal
        open={checkinModalOpen}
        title="체크인 입력"
        description={selectedMember ? `${selectedMember.name} 체크인 기록` : "체크인"}
        onClose={() => setCheckinModalOpen(false)}
      >
        {selectedMember ? (
          <CheckinForm
            staffEmail={actingStaffEmail}
            onSubmit={async (payload) => {
              await addCheckin(selectedMember.id, payload.handledBy, payload.memo);
              memberWorkspace.refreshWorkspace();
              setCheckinModalOpen(false);
            }}
          />
        ) : null}
      </Modal>

      {permissions.canManageBilling ? (
        <Modal
          open={billingModalOpen}
          title="결제 기록 추가"
          description={selectedMember ? `${selectedMember.name} 결제 입력` : "결제 기록"}
          onClose={() => setBillingModalOpen(false)}
        >
          {selectedMember ? (
            <BillingRecordForm
              memberId={selectedMember.id}
              staffEmail={actingStaffEmail}
              onSubmit={async (payload) => {
                await createBillingRecord(payload);
                memberWorkspace.refreshWorkspace();
                setBillingModalOpen(false);
              }}
            />
          ) : null}
        </Modal>
      ) : null}

      {(permissions.canCreatePtPackage || permissions.canCreatePtSession) ? (
        <Modal
          open={ptModalOpen}
          title="PT 관리"
          description={selectedMember ? `${selectedMember.name} PT 패키지 및 세션` : "PT 관리"}
          onClose={() => setPtModalOpen(false)}
        >
          {selectedMember ? (
            <PtManagementForm
              memberId={selectedMember.id}
              staffEmail={actingStaffEmail}
              ptPackages={memberWorkspace.workspace.ptPackages}
              allowPackageCreate={permissions.canCreatePtPackage}
              onCreatePackage={async (payload) => {
                await createPtPackage(payload);
                memberWorkspace.refreshWorkspace();
              }}
              onCreateSession={async (payload) => {
                await createPtSession(payload);
                memberWorkspace.refreshWorkspace();
                setPtModalOpen(false);
              }}
            />
          ) : null}
        </Modal>
      ) : null}

      {permissions.canManageRefund ? (
        <Modal
          open={refundModalOpen}
          title="환불/해지 처리"
          description={selectedMember ? `${selectedMember.name} 처리 이력 추가` : "환불/해지"}
          onClose={() => setRefundModalOpen(false)}
        >
          {selectedMember ? (
            <RefundCancellationForm
              memberId={selectedMember.id}
              staffEmail={actingStaffEmail}
              onSubmit={async (payload) => {
                await createRefundCancellation(payload);
                memberWorkspace.refreshWorkspace();
                setRefundModalOpen(false);
              }}
            />
          ) : null}
        </Modal>
      ) : null}
    </main>
  );
}
