import { apiRequest } from "../../../shared/api/client";

export function createCheckin(payload) {
  return apiRequest("/checkins", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
