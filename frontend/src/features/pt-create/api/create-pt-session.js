import { apiRequest } from "../../../shared/api/client";

export function createPtSession(payload) {
  return apiRequest("/pt/sessions", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
