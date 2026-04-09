import type { Chat, Message } from "../../features/chat/chatTypes";
import type { Api } from "./apiTypes";

const messages: Message[] = [{
    id: "000",
    chatId: "000",
    senderId: "mum",
    content: "Good night",
    createdAt: "2025-02-05 23:50",
    readAt: "2025-02-05 23:51",
    status: "sent"
  },{
    id: "001",
    chatId: "000",
    senderId: "mum",
    content: "Have you slept?",
    createdAt: "2025-02-05 23:55",
    status: "sent"
  },{
    id: "002",
    chatId: "001",
    senderId: "dad",
    content: "How is it going?",
    createdAt: "2025-02-04 10:00",
    readAt: "2025-02-04 10:10",
    status: "sent"
  }]
  
const chats: Chat[] = [{
    id: "000",
    otherUserId: "mum",
    lastMessage: "Good night",
    lastMessageAt: "2025-02-05 23:50",
    unreadCount: 1
  },{
    id: "001",
    otherUserId: "dad",
    lastMessage: "How is it going?",
    lastMessageAt: "2025-02-04 10:00",
    unreadCount: 0
  }]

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
      accessToken: "fake-token"
    };
  },

  async getMessages(chatId) {
    return messages.filter(message => message.chatId === chatId).map(message => ({ ...message }));
  },

  async sendMessage(chatId, content) {
    const newMessage:Message = {
      id: Date.now().toString(),
      chatId: chatId,
      senderId: "me",
      content: content,
      createdAt: new Date().toISOString(),
      status: "sent"
    }
    messages.push(newMessage);
    return { ...newMessage };
  },

  async getChats() {
    return [...chats]
      .sort((a, b) => new Date(b.lastMessageAt).getTime() - new Date(a.lastMessageAt).getTime())
      .map(chat => ({ ...chat }));
  }
}
