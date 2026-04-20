import { apiRequest } from "../../../shared/api/client";

export function fetchRefundCancellations(memberId) {
  return apiRequest(`/refund-cancellations/member/${memberId}`);
}
