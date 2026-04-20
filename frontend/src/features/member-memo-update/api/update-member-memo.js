import { apiRequest } from "../../../shared/api/client";

export function updateMemberMemo(memberId, memo) {
  return apiRequest(`/members/${memberId}/memo`, {
    method: "PATCH",
    body: JSON.stringify({ memo }),
  });
}
