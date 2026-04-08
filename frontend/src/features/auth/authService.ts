import type { LoginResponse } from "./authTypes";
import apiClient from "../../shared/api/apiClient"

export async function register(email: string, password: string): Promise<void> {
  return apiClient.post("/auth/register", { email, password });
}

export async function login(email: string, password: string): Promise<LoginResponse> {
  const res = await apiClient.post<LoginResponse>("/auth/login", { email, password });
  return res.data;
}

