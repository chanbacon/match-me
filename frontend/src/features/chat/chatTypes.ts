export type Chat = {
  id: string,
  otherUserId: string,
  lastMessage: string,
  lastMessageAt: string,
  hasUnread: boolean,
  otherUserName?: string
}

export type Message = {
  id: string,
  chatId: string,
  senderId: string,
  content: string,
  createdAt: string,
  status: "sending" | "sent" | "failed",
  readAt?: string | null,
  clientMessageId?: string
}

export type IncomingMessage = {
  id: string,
  chatId: string,
  senderId: string,
  content: string,
  createdAt: string,
  clientMessageId?: string
}

export type ChatResponse = {
  id: string,
  participantsIds: string[],
  messages: Message[],
  createdAt: string
}