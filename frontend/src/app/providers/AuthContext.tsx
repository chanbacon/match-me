import { createContext, useContext } from "react";
import type { User } from "../../shared/types/user";

type AuthContextType = {
  me: User | undefined,
  token: string | null,
  isAuthenticated: boolean,
  isLoading: boolean,
  login: (token: string) => Promise<void>,
  logout: () => void;
}

export const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function useAuth() {
  const authContext = useContext(AuthContext);
  if (!authContext) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return authContext;
}
