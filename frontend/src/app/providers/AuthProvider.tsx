import type { ReactNode } from "react";
import { useEffect, useState } from "react";
import { useQueryClient } from "@tanstack/react-query"
import { jwtDecode } from "jwt-decode";

import { AuthContext } from "./AuthContext";
import { useMe } from "../../shared/hooks/useMe";
import {
  clearStoredToken,
  getStoredToken,
  setStoredToken,
} from "../../shared/auth/tokenStorage";

type Props = {
  children: ReactNode;
};

export function AuthProvider ({ children }: Props) {
  const queryClient = useQueryClient();
  const [ token, setToken ] = useState<string | null>(getStoredToken())
  const { data: me, isLoading } = useMe(token);
  const isAuthenticated = !!token;

  useEffect(() => {
    if (!token) return
    handleToken(token);
  })

  async function login(token: string) {
    if (!token) return;
    handleToken(token);
    queryClient.removeQueries({ queryKey: ["me"] });
    await queryClient.refetchQueries({ queryKey: ["me"], type: "active" });
  }

  function logout() {
    clearStoredToken();
    setToken(null);
    queryClient.clear();
  }

  function handleToken(token: string) {
    const decoded = jwtDecode<{ exp: number }>(token);
    const exp = decoded.exp;
    const expiresIn = exp * 1000 - Date.now();
    if (expiresIn <= 0) {
      logout();
    } else {
      setStoredToken(token);
      setToken(token);
      setInterval(() => logout(), expiresIn)
    }
  }

  return (
    <AuthContext.Provider value={{ me, token, isAuthenticated, isLoading, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
};
