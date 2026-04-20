import { useState } from "react";
import { PrimaryButton } from "../../../shared/ui/Button";

const initialForm = {
  type: "CANCELLATION",
  reason: "",
};

export default function RefundCancellationForm({ memberId, staffEmail, onSubmit }) {
  const [form, setForm] = useState(initialForm);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  async function handleSubmit(event) {
    event.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      await onSubmit({
        memberId,
        type: form.type,
        reason: form.reason,
        processedBy: staffEmail,
      });
      setForm(initialForm);
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setSubmitting(false);
    }
  }

  function handleChange(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  }

  return (
    <form className="member-form" onSubmit={handleSubmit}>
      <label className="field-label">
        처리 유형
        <select name="type" value={form.type} onChange={handleChange}>
          <option value="CANCELLATION">CANCELLATION</option>
          <option value="REFUND">REFUND</option>
        </select>
      </label>

      <label className="field-label">
        사유
        <textarea name="reason" rows="4" value={form.reason} onChange={handleChange} required />
      </label>

      {error ? <p className="field-error">{error}</p> : null}
      <PrimaryButton type="submit" disabled={submitting}>
        {submitting ? "저장 중..." : "환불/해지 저장"}
      </PrimaryButton>
    </form>
  );
}
