import { useQuery } from "@tanstack/react-query";
import apiClient from "../api/apiClient";
import { getStoredToken } from "../auth/tokenStorage";
import type { User } from "../types/user";

export function useMe(token?: string | null) {
  const activeToken = token ?? getStoredToken();

  return useQuery({
      queryKey: ["me", activeToken],
      queryFn: async () => {
          const res = await apiClient.get<User>("/me");
          return res.data;
      },
      enabled: !!activeToken,
      refetchOnWindowFocus: false,
      retry: false
  });
}
