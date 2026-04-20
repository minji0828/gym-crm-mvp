import { AUTH_STORAGE_KEY, AUTH_UNAUTHORIZED_EVENT } from "../config/auth";

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api";
let refreshPromise = null;

function readAuthState() {
  const raw = localStorage.getItem(AUTH_STORAGE_KEY);
  if (!raw) {
    return null;
  }

  try {
    return JSON.parse(raw);
  } catch {
    localStorage.removeItem(AUTH_STORAGE_KEY);
    return null;
  }
}

function writeAuthState(authState) {
  localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(authState));
}

async function performRequest(path, options = {}, accessToken = "") {
  return fetch(`${API_BASE_URL}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(accessToken ? { Authorization: `Bearer ${accessToken}` } : {}),
      ...(options.headers ?? {}),
    },
    ...options,
  });
}

async function refreshAccessToken() {
  if (refreshPromise) {
    return refreshPromise;
  }

  refreshPromise = (async () => {
    const authState = readAuthState();
    const refreshToken = authState?.refreshToken;
    if (!refreshToken) {
      throw new Error("리프레시 토큰이 없습니다.");
    }

    const response = await performRequest("/auth/refresh", {
      method: "POST",
      body: JSON.stringify({ refreshToken }),
    });

    if (!response.ok) {
      throw new Error("토큰 갱신에 실패했습니다.");
    }

    const payload = await response.json();
    const nextState = {
      accessToken: payload.accessToken,
      accessTokenExpiresIn: payload.accessTokenExpiresIn,
      refreshToken: payload.refreshToken,
      refreshTokenExpiresIn: payload.refreshTokenExpiresIn,
      tenantId: payload.tenantId,
      staff: payload.staff,
    };
    writeAuthState(nextState);
    return nextState.accessToken;
  })();

  try {
    return await refreshPromise;
  } finally {
    refreshPromise = null;
  }
}

export async function apiRequest(path, options = {}, retry = true) {
  const accessToken = readAuthState()?.accessToken ?? "";
  const response = await performRequest(path, options, accessToken);

  if (!response.ok) {
    const payload = await response.json().catch(() => ({}));
    if (response.status === 401 && retry && path !== "/auth/login" && path !== "/auth/refresh" && path !== "/auth/logout") {
      try {
        await refreshAccessToken();
        return apiRequest(path, options, false);
      } catch {
        window.dispatchEvent(new CustomEvent(AUTH_UNAUTHORIZED_EVENT));
      }
    }
    if (response.status === 401) {
      window.dispatchEvent(new CustomEvent(AUTH_UNAUTHORIZED_EVENT));
    }
    const error = new Error(payload.message ?? "요청 처리에 실패했습니다.");
    error.status = response.status;
    throw error;
  }

  if (response.status === 204) {
    return null;
  }

  return response.json();
}
