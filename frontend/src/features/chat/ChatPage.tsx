import { useEffect, useState, useRef, useMemo } from "react";
import { useLocation } from "react-router-dom";

import type { Chat, Message } from "./chatTypes";
import ChatList from "./components/ChatList";
import ChatWindow from "./components/ChatWindow";
import * as chatService from "./chatService";
import { useWebSocket } from "../../app/providers/WebSocketContext";
import { useMe } from "../../shared/hooks/useMe";
import "./ChatPage.css"
import { getUserById } from "../connections/connectionsService";

export default function ChatPage() {
  const { clientRef, isConnected, onlineUsers, subscribeToPresence } = useWebSocket();
  const { data: me } = useMe();
  const timeoutRef = useRef<number | null>(null);
  const [ chats, setChats ] = useState<Chat[]>([]);
  const [ messages, setMessages ] = useState<Message[]>([]);
  const [ page, setPage ] = useState(0);
  const [ activeChatId, setActiveChatId ] = useState<string | null>(null);
  const [ error, setError ] = useState<string | null>(null);
  const [ isTyping, setIsTyping ] = useState(false);
  const [ isOtherUserTyping, setIsOtherUserTyping ] = useState(false); 
  const [ hasMore, setHasMore ] = useState(false);
  const [ isLoadingMore, setIsLoadingMore ] = useState(true);
  const location = useLocation();
  const initialChatId = location.state?.chatId;
  
  const PAGE_SIZE = 20;

  useEffect(() => {
    if (initialChatId) {
      setActiveChatId(initialChatId);
    }
  }, [initialChatId]);
 
  useEffect(() => {
    async function fetchChats() {
      try {
        const res = await chatService.getChats();
        const mapped = await Promise.all(
          res.map(async (chat) => {
            const otherUserId = chat.otherUserId;
            const user = await getUserById(otherUserId); 
            return {
              id: chat.id,
              otherUserId,
              otherUserName: user.name,
              lastMessage: chat.lastMessage,
              lastMessageAt: chat.lastMessageAt,
              hasUnread: chat.hasUnread,
            };
          })
        );
        setError(null);
        setChats(mapped);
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
      setHasMore(true);
      setIsLoadingMore(false);
      if (!activeChatId) {
        setMessages([]);
        return;
      } 
      const currentChatId = activeChatId;
      try {
        let page = 0;
        let lastMessages: Message[] = [];
        let fetched: Message[];
        do {
          fetched = await chatService.getMessages(currentChatId, page, PAGE_SIZE);
          if (currentChatId !== activeChatId) return; 
          if (fetched.length > 0) {
            lastMessages = fetched;
          }
          page++;
        } while (fetched.length > 0);
        setMessages(lastMessages);
        setPage(page - 2);
        setError(null);
      } catch (err) {
        setMessages([]);
        setPage(0);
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
    async function markAsReadIfActive() {
      if (!activeChatId) return;
      try {
        await chatService.markChatAsRead(activeChatId);
        setError(null);
      } catch (err) {
        if (err instanceof Error) {
          setError(err.message);
        } else {
          setError("Failed to mark chat as read");
        }
      }
    }
    let alreadyMarked = false;
    if (!isConnected || !clientRef.current || !me) return;
    const messageSub = clientRef.current.subscribe("/user/queue/messages", (message) => {
      const incomingMessage = JSON.parse(message.body);
      if (incomingMessage.chatId === activeChatId) {
        if (!alreadyMarked) {
          markAsReadIfActive();
          alreadyMarked = true;
        }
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

      setChats(prev => {
        const exists = prev.some(chat => chat.id === incomingMessage.chatId);
        let updatedChats;
        if (!exists) {
          updatedChats = [
            ...prev,
            {
              id: incomingMessage.chatId,
              otherUserId: incomingMessage.senderId === me.id ? incomingMessage.receiverId : incomingMessage.senderId,
              lastMessage: incomingMessage.content,
              lastMessageAt: incomingMessage.createdAt,
              hasUnread: true,
            }
          ];
        } else {
          updatedChats = prev.map(chat => {
            if (chat.id === incomingMessage.chatId) {
              return { 
                ...chat, 
                lastMessage: incomingMessage.content, 
                lastMessageAt: incomingMessage.createdAt,
                hasUnread: incomingMessage.chatId !== activeChatId, 
              };
            }
            return chat;
          });
        }
        return sortChats(updatedChats);
      });
    })

    const typingSub = clientRef.current.subscribe("/user/queue/typing", (message) => {
      const data = JSON.parse(message.body);
      if (data.chatId !== activeChatId) return;
      if (data.userId === me.id) return;
      if (data.isTyping) {
        setIsOtherUserTyping(true);
        if (timeoutRef.current) {
          clearTimeout(timeoutRef.current);
        }
        timeoutRef.current = setTimeout(() => {
          setIsOtherUserTyping(false);
        }, 2000);
      } else {
        setIsOtherUserTyping(false);
        if (timeoutRef.current) {
          clearTimeout(timeoutRef.current);
          timeoutRef.current = null;
        }
      }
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

  const chatUserIds = useMemo(() => {
    return chats.map(chat => chat.otherUserId);
  }, [chats]);

  useEffect(() => {
    if (!chatUserIds.length) return;
    subscribeToPresence(chatUserIds);
  }, [chatUserIds]);

  async function loadOlderMessages() {
    if (!activeChatId || page === 0) return;
    setIsLoadingMore(true);
    const nextPage = page - 1;
    const older = await chatService.getMessages(activeChatId, nextPage, PAGE_SIZE);
    if (older.length < PAGE_SIZE) {
      setHasMore(false);
    }
    setMessages(prev => [...older, ...prev]);
    setPage(nextPage);
    setIsLoadingMore(false);
  }

  async function handleSelectChat(chatId: string) {
    setActiveChatId(chatId);
    setChats(prev => 
      prev.map(chat => 
        chat.id === chatId ? 
          { ...chat, hasUnread: false } : chat
      )
    )
    try {
      await chatService.markChatAsRead(chatId);
      setError(null);
    } catch (err) {
      if (err instanceof Error) {
        setError(err.message);
      } else {
        setError("Something went wrong");
      }
    }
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
      if (chatId !== activeChatId) return;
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
    <div className={`chat-page ${activeChatId ? "show-chat" : ""}`}>
      {error && <div className="chat-page__error">{error}</div>}
      <div className="chat-page__sidebar">
        <ChatList 
          chats={chats} 
          activeChatId={activeChatId} 
          onlineUsers={onlineUsers} 
          onSelectChat={handleSelectChat}/>
      </div>
      <div className="chat-page__main">
        <ChatWindow 
          activeChatId={activeChatId} 
          meId={me?.id} 
          messages={messages} 
          onSendMessage={handleSendMessage} 
          onRetry={handleRetry} 
          onTyping={handleTyping} 
          onBack={() => setActiveChatId(null)}
          isOtherUserTyping={isOtherUserTyping}
          onLoadOlderMessages={loadOlderMessages}
          hasMore={hasMore}
          isLoadingMore={isLoadingMore}/>
      </div>
    </div>
  )
};
