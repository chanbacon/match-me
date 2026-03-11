import type { LoginResponse } from "../../features/auth/authTypes";

export type Api = {
    register(email: string, password: string): Promise<void>
    login(email: string, password: string): Promise<LoginResponse>
}