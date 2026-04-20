import { useState } from "react";
import { PrimaryButton } from "../../../shared/ui/Button";

const initialPackageForm = {
  trainerName: "",
  totalSessions: "10",
  remainingSessions: "10",
  expiresAt: "",
};

const initialSessionForm = {
  ptPackageId: "",
  sessionDate: "",
  note: "",
};

export default function PtManagementForm({
  memberId,
  staffEmail,
  ptPackages,
  allowPackageCreate = true,
  onCreatePackage,
  onCreateSession,
}) {
  const [packageForm, setPackageForm] = useState(initialPackageForm);
  const [sessionForm, setSessionForm] = useState(initialSessionForm);
  const [packageError, setPackageError] = useState("");
  const [sessionError, setSessionError] = useState("");
  const [packageSubmitting, setPackageSubmitting] = useState(false);
  const [sessionSubmitting, setSessionSubmitting] = useState(false);

  async function submitPackage(event) {
    event.preventDefault();
    setPackageSubmitting(true);
    setPackageError("");

    try {
      await onCreatePackage({
        memberId,
        trainerName: packageForm.trainerName,
        totalSessions: Number(packageForm.totalSessions),
        remainingSessions: Number(packageForm.remainingSessions),
        expiresAt: packageForm.expiresAt,
      });
      setPackageForm(initialPackageForm);
    } catch (error) {
      setPackageError(error.message);
    } finally {
      setPackageSubmitting(false);
    }
  }

  async function submitSession(event) {
    event.preventDefault();
    setSessionSubmitting(true);
    setSessionError("");

    try {
      await onCreateSession({
        ptPackageId: Number(sessionForm.ptPackageId),
        sessionDate: sessionForm.sessionDate,
        note: sessionForm.note,
        handledBy: staffEmail,
      });
      setSessionForm(initialSessionForm);
    } catch (error) {
      setSessionError(error.message);
    } finally {
      setSessionSubmitting(false);
    }
  }

  function updatePackageForm(event) {
    const { name, value } = event.target;
    setPackageForm((current) => ({ ...current, [name]: value }));
  }

  function updateSessionForm(event) {
    const { name, value } = event.target;
    setSessionForm((current) => ({ ...current, [name]: value }));
  }

  return (
    <div className="modal-section-grid">
      {allowPackageCreate ? (
        <form className="member-form modal-subcard" onSubmit={submitPackage}>
          <div>
            <p className="section-label">PT 패키지</p>
            <h3>패키지 추가</h3>
          </div>
          <label className="field-label">
            담당 트레이너
            <input name="trainerName" value={packageForm.trainerName} onChange={updatePackageForm} required />
          </label>
          <div className="form-field-grid">
            <label className="field-label">
              총 횟수
              <input
                name="totalSessions"
                type="number"
                min="1"
                value={packageForm.totalSessions}
                onChange={updatePackageForm}
                required
              />
            </label>
            <label className="field-label">
              잔여 횟수
              <input
                name="remainingSessions"
                type="number"
                min="0"
                value={packageForm.remainingSessions}
                onChange={updatePackageForm}
                required
              />
            </label>
          </div>
          <label className="field-label">
            만료일
            <input name="expiresAt" type="date" value={packageForm.expiresAt} onChange={updatePackageForm} required />
          </label>
          {packageError ? <p className="field-error">{packageError}</p> : null}
          <PrimaryButton type="submit" disabled={packageSubmitting}>
            {packageSubmitting ? "저장 중..." : "패키지 저장"}
          </PrimaryButton>
        </form>
      ) : (
        <div className="member-form modal-subcard">
          <div>
            <p className="section-label">PT 패키지</p>
            <h3>패키지 추가 권한 없음</h3>
          </div>
          <p className="section-empty">현재 역할에서는 PT 패키지를 새로 만들 수 없습니다.</p>
        </div>
      )}

      <form className="member-form modal-subcard" onSubmit={submitSession}>
        <div>
          <p className="section-label">PT 세션</p>
          <h3>세션 기록</h3>
        </div>
        <label className="field-label">
          대상 패키지
          <select name="ptPackageId" value={sessionForm.ptPackageId} onChange={updateSessionForm} required>
            <option value="">패키지 선택</option>
            {ptPackages.map((pkg) => (
              <option key={pkg.id} value={pkg.id}>
                {pkg.trainerName} · 잔여 {pkg.remainingSessions}회
              </option>
            ))}
          </select>
        </label>
        <label className="field-label">
          수업일
          <input name="sessionDate" type="date" value={sessionForm.sessionDate} onChange={updateSessionForm} required />
        </label>
        <label className="field-label">
          수업 메모
          <textarea name="note" rows="4" value={sessionForm.note} onChange={updateSessionForm} />
        </label>
        {sessionError ? <p className="field-error">{sessionError}</p> : null}
        <PrimaryButton type="submit" disabled={sessionSubmitting || ptPackages.length === 0}>
          {sessionSubmitting ? "저장 중..." : "세션 저장"}
        </PrimaryButton>
      </form>
    </div>
  );
}
