import type { Api } from "./apiTypes";

export const mockApi: Api = {
  async register(email, _password) {
    if (email === "already_registered_email@abc.com") {
      throw new Error("Email already registered");
    }
  },

  async login(email, password) {
    if (email !== "abc@abc.com" || password !== "password") {
      throw new Error("Invalid email or password");
    }
    return {
      token: "fake-token"
    };
  },
}
