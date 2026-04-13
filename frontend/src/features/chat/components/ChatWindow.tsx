import type { Message } from "../chatTypes";
import { MessageList } from "./MessageList";
import { MessageInput } from "./MessageInput";

interface Props {
  activeChatId: string | null,
  messages: Message[],
  onSendMessage: (content: string) => void,
  onRetry: (messageId: string) => void
}  

export default function ChatWindow( { activeChatId, messages, onSendMessage, onRetry }: Props) {
  if (!activeChatId) {
    return <div>Choose a chat to display messages</div>
  } 
  return (
    <div>
      <MessageList messages={messages} onRetry={onRetry}/>
      <MessageInput onSendMessage={onSendMessage} />
    </div>
  )
}