import { useState } from "react";
import { PrimaryButton } from "../../../shared/ui/Button";

const initialForm = {
  amount: "",
  status: "UNPAID",
  dueDate: "",
};

export default function BillingRecordForm({ memberId, staffEmail, onSubmit }) {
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
        amount: Number(form.amount),
        status: form.status,
        dueDate: form.dueDate,
        updatedBy: staffEmail,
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
      <div className="form-field-grid">
        <label className="field-label">
          청구 금액
          <input name="amount" type="number" min="0" value={form.amount} onChange={handleChange} required />
        </label>
        <label className="field-label">
          결제 상태
          <select name="status" value={form.status} onChange={handleChange}>
            <option value="PAID">PAID</option>
            <option value="UNPAID">UNPAID</option>
            <option value="OVERDUE">OVERDUE</option>
          </select>
        </label>
      </div>

      <label className="field-label">
        마감일
        <input name="dueDate" type="date" value={form.dueDate} onChange={handleChange} required />
      </label>

      {error ? <p className="field-error">{error}</p> : null}
      <PrimaryButton type="submit" disabled={submitting}>
        {submitting ? "저장 중..." : "결제 기록 저장"}
      </PrimaryButton>
    </form>
  );
}
