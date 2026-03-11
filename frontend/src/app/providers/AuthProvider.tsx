import type { ReactNode } from "react";
import { useState } from "react";

import { AuthContext } from "./AuthContext";

type Props = {
  children: ReactNode;
};

export function AuthProvider ({ children }: Props) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem("token")); 
  
  const login = (token: string) => {
    setToken(token);
    localStorage.setItem("token", token);
  }

  const logout = () => {
    setToken(null);
    localStorage.removeItem("token");
  }

  return (
    <AuthContext.Provider value={{ token, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
};