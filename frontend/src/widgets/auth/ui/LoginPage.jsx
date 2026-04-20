import { useState } from "react";
import { useAuth } from "../../../app/providers/AuthProvider";
import { useTenant } from "../../../app/providers/TenantProvider";
import { PrimaryButton, SecondaryButton } from "../../../shared/ui/Button";

const demoCredentials = {
  "demo-gym": [
    { label: "OWNER", email: "manager@demo-gym.local", password: "demo-owner-1234" },
    { label: "FRONT_DESK", email: "frontdesk@demo-gym.local", password: "demo-desk-1234" },
  ],
  "river-fitness": [
    { label: "MANAGER", email: "manager@river-fitness.local", password: "demo-manager-1234" },
  ],
  "strong-lab": [
    { label: "TRAINER", email: "trainer@strong-lab.local", password: "demo-trainer-1234" },
  ],
};

export default function LoginPage() {
  const { tenantId, setTenantId, tenantOptions } = useTenant();
  const { login } = useAuth();
  const [form, setForm] = useState({
    email: demoCredentials[tenantId]?.[0]?.email ?? "",
    password: demoCredentials[tenantId]?.[0]?.password ?? "",
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  function handleTenantChange(nextTenantId) {
    setTenantId(nextTenantId);
    setForm({
      email: demoCredentials[nextTenantId]?.[0]?.email ?? "",
      password: demoCredentials[nextTenantId]?.[0]?.password ?? "",
    });
  }

  function handleChange(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setSubmitting(true);
    setError("");

    try {
      await login({
        tenantId,
        email: form.email,
        password: form.password,
      });
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="auth-shell">
      <section className="auth-layout">
        <div className="auth-copy-panel">
          <p className="headline-eyebrow">Gym CRM Secure Login</p>
          <h1>헬스장별 운영 계정으로 로그인합니다.</h1>
          <p className="headline-copy">
            이제 대시보드는 JWT Bearer Token 인증 뒤에만 열립니다. 멀티테넌시는 토큰의 tenantId
            클레임으로 고정되고, 직원 권한은 서버에서 최종 검증합니다.
          </p>
          <div className="inline-policy-list">
            <span>Spring Security</span>
            <span>JWT Access Token</span>
            <span>Tenant Claim 분리</span>
          </div>
          <div className="demo-account-card">
            <p className="section-label">로컬 데모 계정</p>
            <ul className="demo-account-list">
              {(demoCredentials[tenantId] ?? []).map((account) => (
                <li key={account.email}>
                  <strong>{account.label}</strong>
                  <span>{account.email}</span>
                  <code>{account.password}</code>
                </li>
              ))}
            </ul>
          </div>
        </div>

        <form className="auth-form-panel" onSubmit={handleSubmit}>
          <div className="section-header compact">
            <div>
              <p className="section-label">로그인</p>
              <h2>운영자 인증</h2>
            </div>
          </div>

          <label className="field-label">
            헬스장
            <select value={tenantId} onChange={(event) => handleTenantChange(event.target.value)}>
              {tenantOptions.map((tenant) => (
                <option key={tenant.id} value={tenant.id}>
                  {tenant.name}
                </option>
              ))}
            </select>
          </label>

          <label className="field-label">
            이메일
            <input
              name="email"
              type="email"
              value={form.email}
              onChange={handleChange}
              placeholder="staff@gym.local"
              required
            />
          </label>

          <label className="field-label">
            비밀번호
            <input
              name="password"
              type="password"
              value={form.password}
              onChange={handleChange}
              placeholder="비밀번호"
              required
            />
          </label>

          {error ? <p className="field-error">{error}</p> : null}

          <div className="auth-action-row">
            <PrimaryButton type="submit" disabled={submitting}>
              {submitting ? "로그인 중..." : "로그인"}
            </PrimaryButton>
            <SecondaryButton
              type="button"
              onClick={() => handleTenantChange("demo-gym")}
              disabled={submitting}
            >
              데모 계정으로 초기화
            </SecondaryButton>
          </div>
        </form>
      </section>
    </main>
  );
}
