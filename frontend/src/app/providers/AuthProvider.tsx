import type { ReactNode } from "react";
import { useState } from "react";
import { useQueryClient } from "@tanstack/react-query"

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
  const isAuthenticated = !!me;

  async function login(token: string) {
    if (!token) return;
    setStoredToken(token);
    setToken(token);
    queryClient.removeQueries({ queryKey: ["me"] });
    await queryClient.refetchQueries({ queryKey: ["me"], type: "active" });
  }

  function logout() {
    clearStoredToken();
    setToken(null);
    queryClient.clear();
  }

  return (
    <AuthContext.Provider value={{ me, token, isAuthenticated, isLoading, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
};
