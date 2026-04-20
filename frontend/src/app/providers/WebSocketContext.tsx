import { createContext, useContext } from "react";
import { Client } from "@stomp/stompjs"

type WebSocketContextType = {
  clientRef: React.RefObject<Client | null>,
  isConnected: boolean,
  onlineUsers: Set<string>,
  subscribeToPresence: (userIds: string[]) => void;
}

export const WebSocketContext = createContext<WebSocketContextType | undefined>(undefined);

export function useWebSocket() {
  const webSocket = useContext(WebSocketContext);
  if (!webSocket) {
    throw new Error("useWebSocket must be used within WebSocketProvider");
  }
  return webSocket;
}
