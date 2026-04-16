import type { ReactNode } from "react";
import { useEffect, useState, useRef } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

import { WebSocketContext } from "./WebSocketContext";
import { useAuth } from "./AuthContext";

type Props = {
  children: ReactNode;
};

export function WebSocketProvider({ children }: Props) {
  const clientRef = useRef<Client | null>(null);
  const [ isConnected, setIsConnected ] = useState(false);
  const [ onlineUsers, setOnlineUsers ] = useState<Set<string>>(new Set());
  const { token } = useAuth();

  useEffect(() => {
    if (!token) return;
    console.log("connecting websocket");
    clientRef.current = new Client({
      webSocketFactory: () => new SockJS("http://localhost:8080/ws"),
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      onConnect: () => {
        setIsConnected(true);
        console.log("connected");
      },
      onDisconnect: () => {
        setIsConnected(false);
        console.log("disconnected");
      }
    });
    clientRef.current.activate();
    return () => {  
      if (clientRef.current?.active) {
        clientRef.current?.deactivate();
      }
    }
  },[token])

  useEffect(() => {
    if (!clientRef.current || !isConnected) return;
    const subscription = clientRef.current.subscribe("/topic/presence", (message) => {
      const event = JSON.parse(message.body);
      if (event.type === "USER_ONLINE") {
        setOnlineUsers(prev => {
          const next = new Set(prev);
          next.add(event.userId);
          return next;
        });
      }
      if (event.type === "USER_OFFLINE") {
        setOnlineUsers(prev => {
          const next = new Set(prev);
          next.delete(event.userId);
          return next;
        })
      }
    });
    return () => subscription.unsubscribe();
  },[isConnected])

  return (
    <WebSocketContext.Provider value={{ clientRef, isConnected, onlineUsers}}>
      {children}
    </ WebSocketContext.Provider>
  )
};