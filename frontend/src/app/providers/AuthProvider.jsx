import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { login as loginRequest } from "../../features/auth/api/login";
import { logout as logoutRequest } from "../../features/auth/api/logout";
import { AUTH_STORAGE_KEY, AUTH_UNAUTHORIZED_EVENT } from "../../shared/config/auth";
import { useTenant } from "./TenantProvider";

const AuthContext = createContext(null);

function readStoredAuth() {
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

export function AuthProvider({ children }) {
  const { setTenantId } = useTenant();
  const [authState, setAuthState] = useState(() => readStoredAuth());

  useEffect(() => {
    if (authState) {
      localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(authState));
      setTenantId(authState.tenantId);
    } else {
      localStorage.removeItem(AUTH_STORAGE_KEY);
    }
  }, [authState, setTenantId]);

  useEffect(() => {
    function handleUnauthorized() {
      setAuthState(null);
    }

    window.addEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized);
    return () => window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized);
  }, []);

  async function login(credentials) {
    const response = await loginRequest(credentials);
    const nextState = {
      accessToken: response.accessToken,
      accessTokenExpiresIn: response.accessTokenExpiresIn,
      refreshToken: response.refreshToken,
      refreshTokenExpiresIn: response.refreshTokenExpiresIn,
      tenantId: response.tenantId,
      staff: response.staff,
    };
    setAuthState(nextState);
    return response;
  }

  async function logout() {
    const refreshToken = authState?.refreshToken;
    try {
      if (refreshToken) {
        await logoutRequest({ refreshToken });
      }
    } finally {
      setAuthState(null);
    }
  }

  const value = useMemo(
    () => ({
      authState,
      accessToken: authState?.accessToken ?? "",
      tenantId: authState?.tenantId ?? "",
      staff: authState?.staff ?? null,
      isAuthenticated: Boolean(authState?.accessToken),
      login,
      logout,
    }),
    [authState],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("AuthProvider 내부에서만 사용할 수 있습니다.");
  }
  return context;
}
