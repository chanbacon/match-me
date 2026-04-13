import apiClient from "../../shared/api/apiClient";
import type { Chat, Message } from "./chatTypes";

export async function getMessages(chatId: string): Promise<Message[]> {
  // const res = await apiClient.get<Message[]>(`/me/chats/${chatId}/messages`);
  // return res.data;
  return messages.filter(message => message.chatId === chatId).map(message => ({ ...message }));
}

export async function getChats(): Promise<Chat[]> {
  // const res = await apiClient.get<Chat[]>("/me/chats");
  // return res.data;
  return [...chats]
    .sort((a, b) => new Date(b.lastMessageAt).getTime() - new Date(a.lastMessageAt).getTime())
    .map(chat => ({ ...chat }));
}

export async function markChatAsRead(chatId: string): Promise<void> {
  return await apiClient.post(`/me/chats/${chatId}/read`);
}

// mock data
const messages: Message[] = [{
    id: "msg_01",
    chatId: "chat_01",
    senderId: "mum",
    content: "Good night",
    createdAt: "2025-02-05T23:50:00Z",
    readAt: "2025-02-05T23:51:00Z",
    status: "sent"
  },{
    id: "mesg_02",
    chatId: "chat_02",
    senderId: "dad",
    content: "Have you slept?",
    createdAt: "2025-02-04T10:00:00Z",
    status: "sent"
  },{
    id: "mesg_03",
    chatId: "chat_03",
    senderId: "bro",
    content: "How is it going?",
    createdAt: "2025-02-06T10:00:00Z",
    readAt: "2025-02-06T10:10:00Z",
    status: "sent"
  }]
  
const chats: Chat[] = [{
    id: "chat_01",
    otherUserId: "mum",
    lastMessage: "Good night",
    lastMessageAt: "2025-02-05T23:50:00Z",
    hasUnread: true
  },{
    id: "chat_02",
    otherUserId: "dad",
    lastMessage: "How is it going?",
    lastMessageAt: "2025-02-04T10:00:00Z",
    hasUnread: false
  }, {
    id: "chat_03",
    otherUserId: "bro",
    lastMessage: "How is it going?",
    lastMessageAt: "2025-02-06T10:00:00Z",
    hasUnread: true
  } ]