import { apiRequest } from "../../../shared/api/client";

export function fetchCurrentStaff() {
  return apiRequest("/staff/current");
}
