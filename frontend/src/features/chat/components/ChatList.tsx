import type { Chat } from "../chatTypes"

interface Props { 
  chats: Chat[],
  activeChatId: string | null,
  onSelectChat: (chatId: string) => void
}

export default function ChatList( {chats, activeChatId, onSelectChat}: Props) {
  return (  
    <div>
      {chats.map(chat => (
        <div key={chat.id} className={chat.id === activeChatId ? "chat active" : "chat"} onClick={() => onSelectChat(chat.id)}>
          <span>{chat.otherUserId}</span><span>{chat.lastMessage}</span><span>{chat.lastMessageAt}</span>
        </div>
      ))}
    </div>
  )
}
