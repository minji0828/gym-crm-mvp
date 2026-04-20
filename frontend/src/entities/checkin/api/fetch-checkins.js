import { apiRequest } from "../../../shared/api/client";

export function fetchCheckins(memberId) {
  return apiRequest(`/checkins/member/${memberId}`);
}
