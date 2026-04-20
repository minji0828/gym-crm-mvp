import { apiRequest } from "../../../shared/api/client";

export function fetchMembers() {
  return apiRequest("/members");
}
