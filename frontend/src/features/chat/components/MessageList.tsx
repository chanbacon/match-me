import { useEffect, useRef } from "react";
import type { Message } from "../chatTypes";
import "./MessageList.css"

interface Props {
	messages: Message[],
  meId: string | undefined,
	onRetry: (messageId: string) => void,
  onLoadOlderMessages: () => void,
  isOtherUserTyping: boolean,
  hasMore: boolean,
  isLoadingMore: boolean,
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

export function MessageList( { messages, meId, onRetry, onLoadOlderMessages, isOtherUserTyping, hasMore, isLoadingMore }: Props) {
  const containerRef = useRef<HTMLDivElement>(null);
  const isFirstLoad = useRef(true);
  const prevScrollHeight = useRef(0);

  useEffect(() => {
    const el = containerRef.current;
    if (!el) return;
    if (prevScrollHeight.current > 0) {
      const diff = el.scrollHeight - prevScrollHeight.current;
      el.scrollTop = diff;
      prevScrollHeight.current = 0;
    }
  }, [messages])

  useEffect(() => {
    const el = containerRef.current;
    if (!el) return;
    if (isFirstLoad.current) {
      el.scrollTop = el.scrollHeight;
      isFirstLoad.current = false;
    }
  }, [messages])

  function handleScroll() {
    const el = containerRef.current;
    if (!el) return;
    console.log({
      top: el.scrollTop,
      hasMore,
      isLoadingMore,
    });
    if (el.scrollTop === 0 && hasMore && !isLoadingMore) {
      prevScrollHeight.current = el.scrollHeight;
      onLoadOlderMessages();
    }
  }

  if (messages.length < 1) {
  return (
    <div className="message-list__empty">
      No previous messages
    </div>
  );
} 
	return (
    <div ref={containerRef} className="message-list" onScroll={handleScroll}>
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