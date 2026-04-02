import type { LoginResponse } from "../../features/auth/authTypes";
import type { Chat, Message } from "../../features/chat/chatTypes";

export type Api = {
    register(email: string, password: string): Promise<void>
    login(email: string, password: string): Promise<LoginResponse>
    getMessages(chatId: string): Promise<Message[]>
    sendMessage(chatId: string, content: string): Promise<Message>
    getChats(): Promise<Chat[]>
}

