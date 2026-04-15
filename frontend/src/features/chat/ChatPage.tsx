import { useEffect, useState, useRef } from "react";
import { useLocation } from "react-router-dom";

import type { Chat, Message } from "./chatTypes";
import ChatList from "./components/ChatList";
import ChatWindow from "./components/ChatWindow";
import * as chatService from "./chatService";
import { useWebSocket } from "../../app/providers/WebSocketContext";
import { useMe } from "../../shared/hooks/useMe";

export default function ChatPage() {
  const { clientRef, isConnected, onlineUsers } = useWebSocket();
  const { data: me } = useMe();
  const timeoutRef = useRef<number | null>(null);
  const [ chats, setChats ] = useState<Chat[]>([]);
  const [ messages, setMessages ] = useState<Message[]>([]);
  const [ activeChatId, setActiveChatId ] = useState<string | null>(null);
  const [ error, setError ] = useState<string | null>(null);
  const [ isTyping, setIsTyping ] = useState(false);
  const [ isOtherUserTyping, setIsOtherUserTyping ] = useState(false); 
  const location = useLocation();
  const initialChatId = location.state?.chatId;

  useEffect(() => {
    if (initialChatId) {
      setActiveChatId(initialChatId);
    }
  }, [initialChatId]);
 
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
    if (!isConnected || !clientRef.current || !me) return;
    console.log("connected to websocket");    
    const messageSub = clientRef.current.subscribe("/user/queue/messages", (message) => {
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

    const typingSub = clientRef.current.subscribe("/user/queue/typing", (message) => {
      const data = JSON.parse(message.body);
      if (data.chatId !== activeChatId) return;
      if (data.senderId === me.id) return;
      setIsOtherUserTyping(data.isTyping);
    })
    
    return () => {
      messageSub.unsubscribe();
      typingSub.unsubscribe();
    };
  }, [isConnected, activeChatId, me]);

  useEffect(() => {
    return () => {
      if (timeoutRef.current) {
        clearTimeout(timeoutRef.current);
      }
    }
  }, [])

  useEffect(() => {
    const interval = setInterval(() => {
      setIsOtherUserTyping(true);

      setTimeout(() => {
        setIsOtherUserTyping(false);
      }, 2000);
    }, 1000);

    return () => clearInterval(interval);
  }, [activeChatId]);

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
    if (!chatId || !me) return;
    const now = new Date().toISOString();
    const clientMessageId = now;
    const newMessage: Message = {
      id: clientMessageId,
      chatId: chatId,
      senderId: me.id,
      content: content,
      createdAt: now,
      status: "sending",
    }
    setMessages(prev => [...prev, newMessage]);
    try {
      if (!clientRef.current || !isConnected) return;
      clientRef.current.publish({
        destination: "/app/chat/send",
        body: JSON.stringify({
          chatId,
          content,
          clientMessageId,  
          senderId: me.id,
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
      if (!clientRef.current || !isConnected || !me) return;
      clientRef.current.publish({
        destination: "/app/chat/send",
        body: JSON.stringify({
          chatId,
          content,
          clientMessageId,
          senderId: me.id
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

  function handleTyping() { 
    const chatId = activeChatId;
    if (!isTyping) { 
      setIsTyping(true);
      sendTyping(true);      
    }
    if (timeoutRef.current) {
      clearTimeout(timeoutRef.current);
    }
    timeoutRef.current = setTimeout(() => {
      if (!chatId) return;
      setIsTyping(false);
      sendTyping(false);
    }, 2000 )
  }

  function sendTyping(isTyping: boolean) {
    if (!activeChatId || !clientRef.current || !isConnected || !me) return;
    const chatId = activeChatId;  
    try {
      clientRef.current.publish({
        destination: "/app/chat/typing",
        body: JSON.stringify({
          chatId,
          senderId: me.id,
          isTyping
        })
      })
    } catch (err) {
      if (err instanceof Error) {
        setError(err.message);
      } else {
        setError("Something went wrong");
      }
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
        <ChatWindow activeChatId={activeChatId} messages={messages} onSendMessage={handleSendMessage} onRetry={handleRetry} onTyping={handleTyping} isTyping={isOtherUserTyping}/>
      </div>
    </div>
  )
};