import { useTenant } from "../../../app/providers/TenantProvider";

export default function TenantSelect() {
  const { tenantId, setTenantId, tenantOptions } = useTenant();

  return (
    <label className="tenant-select">
      <span>헬스장 선택</span>
      <select value={tenantId} onChange={(event) => setTenantId(event.target.value)}>
        {tenantOptions.map((tenant) => (
          <option key={tenant.id} value={tenant.id}>
            {tenant.name}
          </option>
        ))}
      </select>
    </label>
  );
}
