import type { Message } from "../chatTypes";
import "./MessageList.css"

interface Props {
	messages: Message[],
  meId: string | undefined,
	onRetry: (messageId: string) => void,
  className?: string,
  isOtherUserTyping: boolean,
}

function formatMessageTime(dateString: string) {
  const date = new Date(dateString);
  return new Intl.DateTimeFormat("en-GB", {
    day: "2-digit",
    month: "short",
    hour: "2-digit",
    minute: "2-digit",
  }).format(date);
}

export function MessageList( { messages, meId, onRetry, className, isOtherUserTyping }: Props) {
  if (messages.length < 1) {
  return (
    <div className="message-list__empty">
      No previous messages
    </div>
  );
} 
	return (
    <div className={className}>
      {messages.map(message => (
        <div key={message.id} className={message.senderId === meId ? "message-row me" : "message-row other"}>
          <div className="message-bubble">
            <div className="message-content">{message.content}</div>
            <div className="message-meta">
              <span>{formatMessageTime(message.createdAt)}</span>
              {message.status === "sending" && <span>Sending...</span>}
              {message.status === "failed" && (
                <span onClick={() => onRetry(message.id)}>Retry</span>)}
            </div>
          </div>
        </div>
      ))}
      {isOtherUserTyping && (
        <div className="typing-indicator">
          Typing...
        </div>
      )}
    </div>
	)
}