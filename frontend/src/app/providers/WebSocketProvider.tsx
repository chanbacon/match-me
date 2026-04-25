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
  const [ subscribedIds, setSubscribedIds ] = useState<Set<string>>(new Set());

  useEffect(() => {
    if (!token) {
      if (clientRef.current) {
        clientRef.current.deactivate();
        clientRef.current = null;
      }
      return;
    } 
    console.log("connecting websocket");
    const client = new Client({
      webSocketFactory: () => new SockJS(import.meta.env.VITE_API_URL + "/ws"),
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
    clientRef.current = client;
    client.activate();
    return () => {  
      client.deactivate();
    }
  },[token])

  useEffect(() => {
    if (!clientRef.current || !isConnected) return;
    const subscription = clientRef.current.subscribe("/user/queue/presence", (message) => {
      const event = JSON.parse(message.body);
      setOnlineUsers(prev => {
        if (event.userIds) {
          return new Set (event.userIds);
        }
        const next = new Set(prev);
        if (event.status === "USER_ONLINE") next.add(event.userId);
        if (event.status === "USER_OFFLINE") next.delete(event.userId);
        return next;     
      });
    })
    return () => subscription.unsubscribe();
  },[isConnected])

  const subscribeToPresence = (userIds: string[]) => {  
    setSubscribedIds(prev => {
      const next = new Set(prev);
      userIds.forEach(id => next.add(id));
      return next;  
    });
  };

  useEffect(() => {
    if (!isConnected || !clientRef.current) return;
      clientRef.current?.publish({
        destination: "/app/presence/subscribe",
        body: JSON.stringify({ userIds: Array.from(subscribedIds) })
      });
    }, [subscribedIds, isConnected]);

  return (
    <WebSocketContext.Provider value={{ clientRef, isConnected, onlineUsers, subscribeToPresence}}>
      {children}
    </ WebSocketContext.Provider>
  )
};