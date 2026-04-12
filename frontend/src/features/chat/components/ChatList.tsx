import type { Chat } from "../chatTypes"

interface Props { 
  chats: Chat[],
  activeChatId: string | null,
  onlineUsers: Set<string>,
  onSelectChat: (chatId: string) => void
}

export default function ChatList( {chats, activeChatId, onlineUsers, onSelectChat}: Props) {
  return (  
    <div>
      {chats.map(chat => {
        const isOnline = onlineUsers.has(chat.otherUserId);
        return (
        <div key={chat.id} className={chat.id === activeChatId ? "chat active" : "chat"} onClick={() => onSelectChat(chat.id)}>
          <div>
            <span>{chat.otherUserId}</span>
            <span style={{
              width: 8,
              height: 8,
              borderRadius: "50%",
              display: "inline-block",
              marginLeft: 6,
              backgroundColor: isOnline ? "green" : "red",
            }}></span>
          </div>
          <div>{chat.lastMessage}</div>
          <div>{chat.lastMessageAt}</div>
        </div>
      )})}
    </div>
  )
}
