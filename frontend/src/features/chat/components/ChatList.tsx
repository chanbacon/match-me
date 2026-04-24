import type { Chat } from "../chatTypes";
import "./ChatList.css";

interface Props { 
  chats: Chat[],
  activeChatId: string | null,
  onlineUsers: Set<string>,
  onSelectChat: (chatId: string) => void
}

export default function ChatList( {chats, activeChatId, onlineUsers, onSelectChat}: Props) {
  if (!chats || chats.length === 0) {
    return (
      <div className="chat-list__empty">
        No chat to display
      </div>
    );
  }

  return (  
    <div className="chat-list">
      {chats.map(chat => {
        const isActive = chat.id === activeChatId;
        const isOnline = onlineUsers.has(chat.otherUserId);
        return (
          <button 
            key={chat.id} 
            type="button"
            className={`chat-list__item ${isActive ? "chat-list__item--active" : ""}`}
            onClick={() => onSelectChat(chat.id)}
          >
            <div className="chat-list__top">
              <div className="chat-list__user">
                <span 
                  className={`chat-list__status ${isOnline ? "chat-list__status--online" : "chat-list__status--offline"}`}
                />
                <span className="chat-list__name">{chat.otherUserName}</span>
              </div>
              {chat.hasUnread && <span className="chat-list__unread" />}
            </div>
          </button>
        )
      })}
    </div>
  )
}
