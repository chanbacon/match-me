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
				<div>{message.content}</div>
				<div>{message.createdAt}</div>
        {message.status === "sending" && <div>Sending...</div>}
				{message.status === "failed" && 
        <div onClick={() => onRetry(message.id)}>Retry</div>}</div>
      ))}
    </div>
	)
}