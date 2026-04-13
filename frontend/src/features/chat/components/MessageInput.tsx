import { useState } from "react";

interface Props {
    onSendMessage: (content: string) => void
    onTyping: () => void
}

export function MessageInput( { onSendMessage, onTyping }: Props) {
  const [ text, setText ] = useState<string>("");
  return (
    <input 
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
  ) 
}