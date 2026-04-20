import { createContext, useContext, useEffect, useMemo, useState } from "react";
import {
  DEFAULT_TENANT_ID,
  TENANT_STORAGE_KEY,
  defaultTenantOptions,
} from "../../shared/config/tenant";

const TenantContext = createContext(null);

export function TenantProvider({ children }) {
  const [tenantId, setTenantId] = useState(() => {
    return localStorage.getItem(TENANT_STORAGE_KEY) ?? DEFAULT_TENANT_ID;
  });

  useEffect(() => {
    localStorage.setItem(TENANT_STORAGE_KEY, tenantId);
  }, [tenantId]);

  const value = useMemo(
    () => ({
      tenantId,
      setTenantId,
      tenantOptions: defaultTenantOptions,
    }),
    [tenantId],
  );

  return <TenantContext.Provider value={value}>{children}</TenantContext.Provider>;
}

export function useTenant() {
  const context = useContext(TenantContext);
  if (!context) {
    throw new Error("TenantProvider 내부에서만 사용할 수 있습니다.");
  }
  return context;
}
