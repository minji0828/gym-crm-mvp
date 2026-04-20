import { useState } from "react";
import { PrimaryButton } from "../../../shared/ui/Button";

export default function MemberMemoForm({ initialMemo = "", onSubmit }) {
  const [memo, setMemo] = useState(initialMemo);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  async function submit(event) {
    event.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      await onSubmit(memo);
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form className="member-form" onSubmit={submit}>
      <label className="field-label">
        운영 메모
        <textarea
          name="memo"
          rows="6"
          maxLength="1000"
          value={memo}
          onChange={(event) => setMemo(event.target.value)}
          placeholder="회원 상태, 후속 조치, 상담 내용을 기록하세요."
        />
      </label>
      {error ? <p className="field-error">{error}</p> : null}
      <PrimaryButton type="submit" disabled={submitting}>
        {submitting ? "저장 중..." : "메모 저장"}
      </PrimaryButton>
    </form>
  );
}
