import { api } from "../../shared/api/api";
import type { Chat, Message } from "./chatTypes";

export function getMessages(chatId: string): Promise<Message[]> {
    return api.getMessages(chatId);
}

export function sendMessage(chatId: string, content: string): Promise<Message> {
    return api.sendMessage(chatId, content);
}

export function getChats(): Promise<Chat[]> {
    return api.getChats();
}