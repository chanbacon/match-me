import type { ReactNode } from "react";
import { useState } from "react";
import { useQueryClient } from "@tanstack/react-query"

import { AuthContext } from "./AuthContext";
import { useMe } from "../../shared/hooks/useMe";

type Props = {
  children: ReactNode;
};

export function AuthProvider ({ children }: Props) {
  const queryClient = useQueryClient();
  const { data: me, isLoading } = useMe();
  const isAuthenticated = !!me;
  const [ token, setToken ] = useState<string | null>(localStorage.getItem("token"))

  async function login(token: string) {
    if (!token) return;
    localStorage.setItem("token", token);
    setToken(token);
    await queryClient.invalidateQueries({ queryKey: ["me"] });    
  }

  function logout() {
    localStorage.removeItem("token");
    setToken(null);
    queryClient.clear();
  }

  return (
    <AuthContext.Provider value={{ me, token, isAuthenticated, isLoading, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
};