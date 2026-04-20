import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { useTenant } from "./TenantProvider";
import {
  STAFF_STORAGE_KEY,
  defaultStaffOptionsByTenant,
} from "../../shared/config/staff";

const StaffContext = createContext(null);

export function StaffProvider({ children }) {
  const { tenantId } = useTenant();
  const staffOptions = defaultStaffOptionsByTenant[tenantId] ?? [];

  const [staffEmail, setStaffEmail] = useState(() => {
    return localStorage.getItem(STAFF_STORAGE_KEY) ?? staffOptions[0]?.email ?? "";
  });

  useEffect(() => {
    const nextDefaultEmail = staffOptions[0]?.email ?? "";
    const currentBelongsToTenant = staffOptions.some((staff) => staff.email === staffEmail);

    if (!currentBelongsToTenant && nextDefaultEmail) {
      setStaffEmail(nextDefaultEmail);
    }
  }, [tenantId, staffOptions, staffEmail]);

  useEffect(() => {
    if (staffEmail) {
      localStorage.setItem(STAFF_STORAGE_KEY, staffEmail);
    }
  }, [staffEmail]);

  const currentStaff = staffOptions.find((staff) => staff.email === staffEmail) ?? staffOptions[0] ?? null;

  const value = useMemo(
    () => ({
      staffEmail,
      setStaffEmail,
      staffOptions,
      currentStaff,
    }),
    [staffEmail, staffOptions, currentStaff],
  );

  return <StaffContext.Provider value={value}>{children}</StaffContext.Provider>;
}

export function useStaff() {
  const context = useContext(StaffContext);
  if (!context) {
    throw new Error("StaffProvider 내부에서만 사용할 수 있습니다.");
  }
  return context;
}
