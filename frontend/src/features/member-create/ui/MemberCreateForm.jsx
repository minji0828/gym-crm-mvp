import { useState } from "react";
import { PrimaryButton } from "../../../shared/ui/Button";
import { memberFormDefaults } from "../model/member-form-defaults";

export default function MemberCreateForm({ onSubmit }) {
  const [form, setForm] = useState(memberFormDefaults);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  async function handleSubmit(event) {
    event.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      await onSubmit(form);
      setForm(memberFormDefaults);
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setSubmitting(false);
    }
  }

  function updateField(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  }

  return (
    <form className="member-form" onSubmit={handleSubmit}>
      <div className="form-field-grid">
        <label className="field-label">
          회원명
          <input name="name" value={form.name} onChange={updateField} required />
        </label>
        <label className="field-label">
          연락처
          <input name="phone" value={form.phone} onChange={updateField} required />
        </label>
      </div>

      <div className="form-field-grid">
        <label className="field-label">
          비상 연락처
          <input
            name="emergencyContact"
            value={form.emergencyContact}
            onChange={updateField}
          />
        </label>
        <label className="field-label">
          이용권
          <input
            name="membershipPlan"
            value={form.membershipPlan}
            onChange={updateField}
            required
          />
        </label>
      </div>

      <div className="form-field-grid">
        <label className="field-label">
          시작일
          <input
            type="date"
            name="membershipStartDate"
            value={form.membershipStartDate}
            onChange={updateField}
            required
          />
        </label>
        <label className="field-label">
          종료일
          <input
            type="date"
            name="membershipEndDate"
            value={form.membershipEndDate}
            onChange={updateField}
            required
          />
        </label>
      </div>

      <label className="field-label">
        운영 메모
        <textarea name="memo" value={form.memo} onChange={updateField} rows="3" />
      </label>

      {error ? <p className="field-error">{error}</p> : null}

      <PrimaryButton type="submit" disabled={submitting}>
        {submitting ? "등록 중..." : "회원 등록"}
      </PrimaryButton>
    </form>
  );
}
