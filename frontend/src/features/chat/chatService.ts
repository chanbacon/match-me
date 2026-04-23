import apiClient from "../../shared/api/apiClient";
import type { Chat, ChatResponse, Message } from "./chatTypes";

export async function getMessages(chatId: string, page: number, size: number): Promise<Message[]> {
  const res = await apiClient.get<ChatResponse>(`/me/chats/${chatId}`, {
    params: { page, size }
  });
  return res.data.messages.sort(
    (a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime()
  );
}

export async function getChats(): Promise<Chat[]> {
  const res = await apiClient.get<Chat[]>("/me/chats");
  return res.data.sort(
    (a, b) => new Date(b.lastMessageAt).getTime() - new Date(a.lastMessageAt).getTime()
  );
}

export async function markChatAsRead(chatId: string): Promise<void> {
  return await apiClient.post(`/me/chats/${chatId}/read`);
}

export async function getChatByOtherUserId(otherUserId: string): Promise<Chat | null> {
  const res = await apiClient.get(`/me/chats`, {
    params: { otherUserId },
  });
  const chats: Chat[] = res.data;
  return chats.length > 0 ? chats[0] : null;
}

export async function createChat(otherUserId: string): Promise<Chat> {
  const res = await apiClient.post(`/me/chats`, {
    otherUserId,
  });
  return res.data;
}
