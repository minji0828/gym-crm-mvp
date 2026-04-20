import { apiRequest } from "../../../shared/api/client";

export function createPtPackage(payload) {
  return apiRequest("/pt/packages", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
