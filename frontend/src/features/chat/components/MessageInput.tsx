import { useState } from "react";
import "./MessageInput.css"

interface Props {
    onSendMessage: (content: string) => void,
    onTyping: () => void,
    className?: string
}

export function MessageInput( { onSendMessage, onTyping, className }: Props) {
  const [ text, setText ] = useState<string>("");
  return (
    <div className={className}>
      <input 
        className="message-input__field"
        value={text} 
        placeholder="press Enter to send..."
        onChange={(e) => {
          setText(e.target.value);
          onTyping();
        }}
        onKeyDown={(e) => {
          if (e.key === "Enter") {
            e.preventDefault();
            const trimmed = text.trim();
            if (trimmed === "") return;
            onSendMessage(trimmed);
            setText("");
          }
        }}
      />
    </div>
  ) 
}