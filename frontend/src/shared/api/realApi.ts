import apiClient from "./apiClient";
import type { Api } from "./apiTypes";
import type { LoginResponse } from "../../features/auth/authTypes";

export const realApi: Api = {
  async register(email, password) {
    return apiClient.post("/auth/register", { email, password })
  },

  async login(email, password) {
    const res = await apiClient.post<LoginResponse>("/auth/login", { email, password });
    return res.data;
  }
}