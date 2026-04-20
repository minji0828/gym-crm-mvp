import { apiRequest } from "../../../shared/api/client";

export function createMember(payload) {
  return apiRequest("/members", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
