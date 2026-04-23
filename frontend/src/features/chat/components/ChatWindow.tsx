import type { Message } from "../chatTypes";
import { MessageList } from "./MessageList";
import { MessageInput } from "./MessageInput";
import "./ChatWindow.css";

interface Props {
  activeChatId: string | null,
  meId: string | undefined,
  messages: Message[],
  onSendMessage: (content: string) => void,
  onRetry: (messageId: string) => void,
  onTyping: () => void,
  isOtherUserTyping: boolean,
  onLoadOlderMessages: () => void,
  hasMore: boolean,
  isLoadingMore: boolean
}  

export default function ChatWindow( { 
  activeChatId, 
  meId, 
  messages, 
  onSendMessage, 
  onRetry, 
  onTyping, 
  isOtherUserTyping, 
  onLoadOlderMessages,
  hasMore,
  isLoadingMore,
}: Props) {

  if (!activeChatId) {
    return (
      <div className="chat-window__empty">
        Choose a chat to display messages
      </div>
    );
  } 
  return (
    <div className="chat-window">
      <MessageList 
        messages={messages} 
        meId={meId} 
        onRetry={onRetry} 
        onLoadOlderMessages={onLoadOlderMessages}
        isOtherUserTyping={isOtherUserTyping}
        hasMore={hasMore}
        isLoadingMore={isLoadingMore}
        />
      <MessageInput className="message-input" onSendMessage={onSendMessage} onTyping={onTyping}/>
    </div>
  )
}