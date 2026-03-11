import type { LoginResponse } from "./authTypes";
import { api } from "../../shared/api/api";

export async function register(email: string, password: string): Promise<void> {
  return api.register(email, password);
}

export async function login(email: string, password: string): Promise<LoginResponse> {
  return api.login(email, password);
}

