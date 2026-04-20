import { apiRequest } from "../../../shared/api/client";

export function fetchPtPackages(memberId) {
  return apiRequest(`/pt/packages/member/${memberId}`);
}
