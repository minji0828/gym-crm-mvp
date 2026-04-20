import { apiRequest } from "../../../shared/api/client";

export function fetchBillingRecords(memberId) {
  return apiRequest(`/billing-records/member/${memberId}`);
}
