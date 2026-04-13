import type { Message } from "../chatTypes";
import { MessageList } from "./MessageList";
import { MessageInput } from "./MessageInput";

interface Props {
  activeChatId: string | null,
  messages: Message[],
  onSendMessage: (content: string) => void,
  onRetry: (messageId: string) => void
  onTyping: () => void
  isTyping: boolean;
}  

export default function ChatWindow( { activeChatId, messages, onSendMessage, onRetry, onTyping, isTyping }: Props) {
  if (!activeChatId) {
    return <div>Choose a chat to display messages</div>
  } 
  return (
    <div>
      <MessageList messages={messages} onRetry={onRetry}/>
      {isTyping && <div>Typing...</div>}
      <MessageInput onSendMessage={onSendMessage} onTyping={onTyping}/>
    </div>
  )
}