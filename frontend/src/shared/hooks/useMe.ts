import { useQuery } from "@tanstack/react-query";
import apiClient from "../api/apiClient";
import type { User } from "../types/user";


export function useMe() {
  return useQuery({
      queryKey: ["me"],
      queryFn: async () => {
          const res = await apiClient.get<User>("/me");
          return res.data;
      },
      refetchOnWindowFocus: false,
      retry: false
  });
}