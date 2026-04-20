import { API_BASE_URL } from "../../../shared/api/client";

export async function logout(payload) {
  const response = await fetch(`${API_BASE_URL}/auth/logout`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(payload),
  });

  if (!response.ok && response.status !== 204) {
    throw new Error("로그아웃 처리에 실패했습니다.");
  }
}
