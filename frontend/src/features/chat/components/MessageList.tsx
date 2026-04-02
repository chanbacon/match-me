import type { Message } from "../chatTypes";

interface Props {
	messages: Message[],
	onRetry: (messageId: string) => void
}

export function MessageList( { messages, onRetry }: Props) {
	return (
		<div>
      {messages.map(message => (
			  <div key={message.id} className={message.senderId === "me" ? "my-message message" : "other-message message"}>
				<span>{message.content}</span><span>{message.createdAt}</span>
        {message.status === "sending" && <span>Sending...</span>}
				{message.status === "failed" && 
        <span onClick={() => onRetry(message.id)}>Retry</span>}</div>
      ))}
    </div>
	)
}