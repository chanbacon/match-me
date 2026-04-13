// global mockApi not longer used. Real api to be implemented in respective service. This file is to be deleted

import apiClient from "./apiClient";
import type { Api } from "./apiTypes";
import type { LoginResponse } from "../../features/auth/authTypes";
import type { Chat, Message } from "../../features/chat/chatTypes";

export const realApi: Api = {
  async register(email, password) {
    return apiClient.post("/auth/register", { email, password })
  },

  async login(email, password) {
    const res = await apiClient.post<LoginResponse>("/auth/login", { email, password });
    return res.data;
  },

  async getMessages(chatId) {
    const res = await apiClient.get<Message[]>(`/chats/${chatId}/messages`);
    return res.data;
  },

  async getChats() {
    const res = await apiClient.get<Chat[]>("/chats");
    return res.data;
  }
}