export const STAFF_HEADER_NAME = "X-Staff-Email";
export const STAFF_STORAGE_KEY = "gym-crm.staff-email";

export const defaultStaffOptionsByTenant = {
  "demo-gym": [
    { email: "manager@demo-gym.local", name: "김대표", role: "OWNER" },
    { email: "frontdesk@demo-gym.local", name: "이데스크", role: "FRONT_DESK" },
  ],
  "river-fitness": [
    { email: "manager@river-fitness.local", name: "박매니저", role: "MANAGER" },
  ],
  "strong-lab": [
    { email: "trainer@strong-lab.local", name: "정트레이너", role: "TRAINER" },
  ],
};
