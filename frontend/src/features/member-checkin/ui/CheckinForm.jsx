import { useState } from "react";
import { PrimaryButton } from "../../../shared/ui/Button";

export default function CheckinForm({ staffEmail, onSubmit }) {
  const [memo, setMemo] = useState("프런트 체크인");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  async function submit(event) {
    event.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      await onSubmit({
        handledBy: staffEmail,
        memo,
      });
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form className="member-form" onSubmit={submit}>
      <label className="field-label">
        체크인 메모
        <textarea
          name="memo"
          rows="4"
          value={memo}
          onChange={(event) => setMemo(event.target.value)}
          placeholder="출석 메모를 남길 수 있습니다."
        />
      </label>
      {error ? <p className="field-error">{error}</p> : null}
      <PrimaryButton type="submit" disabled={submitting}>
        {submitting ? "기록 중..." : "체크인 저장"}
      </PrimaryButton>
    </form>
  );
}
