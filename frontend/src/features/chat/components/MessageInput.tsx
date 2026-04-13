import { useState } from "react";

interface Props {
    onSendMessage: (content: string) => void
}

export function MessageInput( { onSendMessage }: Props) {
  const [ text, setText ] = useState<string>("");
  return (
    <input 
      value={text} 
      placeholder="press Enter to send..."
      onChange={(e) => {setText(e.target.value)}}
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