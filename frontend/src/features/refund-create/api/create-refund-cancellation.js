import { apiRequest } from "../../../shared/api/client";

export function createRefundCancellation(payload) {
  return apiRequest("/refund-cancellations", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
