import { useEffect, useState } from "react";

import type { Chat, Message } from "./chatTypes";
import ChatList from "./components/ChatList";
import ChatWindow from "./components/ChatWindow";
import * as chatService from "./chatService";
import { useWebSocket } from "../../app/providers/WebSocketContext";

export default function ChatPage() {
  const [ chats, setChats ] = useState<Chat[]>([]);
  const [ messages, setMessages ] = useState<Message[]>([]);
  const [ activeChatId, setActiveChatId ] = useState<string | null>(null);
  const [ error, setError ] = useState<string | null>(null);
  const { clientRef, isConnected, onlineUsers } = useWebSocket();
  
  useEffect(() => {
    async function fetchChats() {
      try {
        const fetchedChats = await chatService.getChats();
        setError(null);
        setChats(fetchedChats);
      } catch (err) {
        setChats([]);
        if (err instanceof Error) {
          setError(err.message);
        } else {
          setError("Something went wrong");
        }
      }
    }
    fetchChats();
  }, []);

  useEffect(() => {
    async function fetchMessages() {
      if (!activeChatId) {
        setMessages([]);
        return;
      } 
      const currentChatId = activeChatId;
      try {
        const fetchedMessages = await chatService.getMessages(currentChatId);
        if (currentChatId !== activeChatId) return;
        setError(null);
        setMessages(fetchedMessages);
      } catch (err) {
        setMessages([]);
        if (err instanceof Error) {
          setError(err.message);
        } else {
          setError("Something went wrong");
        }
      }      
    }
    fetchMessages();
  }, [activeChatId]);

  useEffect(() => {
    if (!isConnected || !clientRef) return;
    if (isConnected) {
      console.log("connected to websocket");
    }
    const subscription = clientRef.subscribe("/user/queue/messages", (message) => {
      const incomingMessage = JSON.parse(message.body);

      if (incomingMessage.chatId === activeChatId) {
        setMessages(prev => {
          let updated = prev.map(message => {
            if (message.id === incomingMessage.clientMessageId) {
              return { ...incomingMessage, status: "sent"}
            }
            return message;
          });
          const exists = updated.some(message => 
            message.id === incomingMessage.clientMessageId ||
            message.id === incomingMessage.id
          );  
          if (!exists) {
            updated = [ ...updated, { ...incomingMessage, status: "sent" }];
          }
          return updated;
        });
      } 

      setChats(prev => sortChats(
        prev.map(chat => {
          if (chat.id === incomingMessage.chatId) {
            return { 
              ...chat, 
              lastMessage: incomingMessage.content, 
              lastMessageAt: incomingMessage.createdAt,
              hasUnread: incomingMessage.chatId !== activeChatId, 
            };
          }
          return chat;
        })
      ))
    });
    return () => {
      subscription.unsubscribe();
    };
  }, [isConnected, activeChatId]);

  async function handleSelectChat(chatId: string) {
    setActiveChatId(chatId);
    setChats(prev => 
      prev.map(chat => 
        chat.id === chatId ? 
          { ...chat, hasUnread: false } : chat
      )
    )
    // try {
    //   await chatService.markChatAsRead(chatId);
    //   setError(null);
    // } catch (err) {
    //   if (err instanceof Error) {
    //     setError(err.message);
    //   } else {
    //     setError("Something went wrong");
    //   }
    // }
  }

  async function handleSendMessage(content: string) {
    const chatId = activeChatId;
    if (!chatId) return;
    const now = new Date().toISOString();
    const clientMessageId = now;
    const newMessage:Message = {
      id: clientMessageId,
      chatId: chatId,
      senderId: "me",
      content: content,
      createdAt: now,
      status: "sending",
    }
    setMessages(prev => [...prev, newMessage]);
    try {
      if (!clientRef || !isConnected) return;
      clientRef.publish({
        destination: "/app/chat/send",
        body: JSON.stringify({
          chatId,
          content,
          clientMessageId,
        }),
      });
    } catch (err) {
      setMessages(prev => 
        prev.map(message => {
          if (message.id === newMessage.id) {
            return {...message, status: "failed"}
          }
          return message;
        })
      )
    } 
  } 

  async function handleRetry(messageId: string) {
    const clientMessageId = messageId;
    const resentMessage = messages.find(message => message.id === messageId);
    if (!resentMessage) return;
    const { chatId, content, status } = resentMessage;
    if (status === "sending") return;
    setMessages(prev => 
      prev.map(message => {
        if (message.id === messageId) {
          return {...message, status: "sending", }
        }
        return message;
      })
    )
    try {
      if (!clientRef || !isConnected) return;
      clientRef.publish({
        destination: "/app/chat/send",
        body: JSON.stringify({
          chatId,
          content,
          clientMessageId,
        }),
      });
    } catch (err) {
      setMessages(prev => 
        prev.map(message => {
          if (message.id === messageId) {
            return {...message, status: "failed"}
          }
          return message;
        })
      )
    } 
  }

  function sortChats(chats: Chat[]) {
    return [...chats].sort((a, b) => 
      new Date(b.lastMessageAt).getTime() - new Date(a.lastMessageAt).getTime());
  }
    
  return (
    <div className="chat-page">
      {error && <div className="error">{error}</div>}
      <div className="chat-list">
        <ChatList chats={chats} activeChatId={activeChatId} onlineUsers={onlineUsers} onSelectChat={handleSelectChat}/>
      </div>
      <div className="chat-window">
        <ChatWindow activeChatId={activeChatId} messages={messages} onSendMessage={handleSendMessage} onRetry={handleRetry}/>
      </div>
    </div>
  )
};