export type Chat = {
    id: string,
    otherUserId: string,
    lastMessage: string,
    lastMessageAt: string,
    unreadCount: number
}

export type Message = {
    id: string,
    chatId: string,
    senderId: string,
    content: string,
    createdAt: string,
    status: "sending" | "sent" | "failed"
    readAt?: string | null
}
