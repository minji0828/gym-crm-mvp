const ALL_ACCESS = new Set(["OWNER", "MANAGER"]);

export function canCreateMember(role) {
  return ALL_ACCESS.has(role) || role === "FRONT_DESK";
}

export function canCheckin(role) {
  return ALL_ACCESS.has(role) || role === "FRONT_DESK";
}

export function canManageBilling(role) {
  return ALL_ACCESS.has(role) || role === "FRONT_DESK";
}

export function canViewBilling(role) {
  return ALL_ACCESS.has(role) || role === "FRONT_DESK";
}

export function canManageRefund(role) {
  return ALL_ACCESS.has(role);
}

export function canViewRefund(role) {
  return ALL_ACCESS.has(role);
}

export function canCreatePtPackage(role) {
  return ALL_ACCESS.has(role);
}

export function canCreatePtSession(role) {
  return ALL_ACCESS.has(role) || role === "TRAINER";
}

export function canViewPt(role) {
  return ALL_ACCESS.has(role) || role === "FRONT_DESK" || role === "TRAINER";
}

export function canEditMemberMemo(role) {
  return ALL_ACCESS.has(role) || role === "FRONT_DESK" || role === "TRAINER";
}

export function getStaffPermissions(role) {
  return {
    canCreateMember: canCreateMember(role),
    canCheckin: canCheckin(role),
    canManageBilling: canManageBilling(role),
    canViewBilling: canViewBilling(role),
    canManageRefund: canManageRefund(role),
    canViewRefund: canViewRefund(role),
    canCreatePtPackage: canCreatePtPackage(role),
    canCreatePtSession: canCreatePtSession(role),
    canViewPt: canViewPt(role),
    canEditMemberMemo: canEditMemberMemo(role),
  };
}
