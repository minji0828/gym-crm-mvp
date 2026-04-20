import { apiRequest } from "../../../shared/api/client";

export function fetchPtSessions(memberId) {
  return apiRequest(`/pt/sessions/member/${memberId}`);
}
