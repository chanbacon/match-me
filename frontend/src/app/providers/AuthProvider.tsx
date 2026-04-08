import type { ReactNode } from "react";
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

  async function login(token: string) {
    if (!token) return;
    localStorage.setItem("token", token);
    await queryClient.invalidateQueries({ queryKey: ["me"] });    
  }

  function logout() {
    localStorage.removeItem("token");
    queryClient.clear();
  }

  return (
    <AuthContext.Provider value={{ me, isAuthenticated, isLoading, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
};