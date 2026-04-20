import { apiRequest } from "../../../shared/api/client";

export function createBillingRecord(payload) {
  return apiRequest("/billing-records", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
