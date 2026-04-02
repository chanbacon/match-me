import type { Chat, Message } from "./chatTypes";
import ChatList from "./components/ChatList";
import ChatWindow from "./components/ChatWindow";
import * as chatService from "./chatService";

import { useEffect, useState } from "react";

export default function ChatPage() {
  const [ chats, setChats ] = useState<Chat[]>([]);
  const [ activeChatId, setActiveChatId ] = useState<string | null>(null);
  const [ messages, setMessages ] = useState<Message[]>([]);
  const [ error, setError ] = useState<string | null>(null);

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
      async function fetchChats() {
        try {
          const fetchedChats = await chatService.getChats();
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
    }, [])

  function handleSelectChat(chatId: string) {
    setActiveChatId(chatId);
  }

  async function handleSendMessage(content: string) {
    const chatId = activeChatId;
    if (!chatId) return;
    const now = new Date().toISOString();
    const newMessage:Message = {
      id: now,
      chatId: chatId,
      senderId: "me",
      content: content,
      createdAt: now,
      status: "sending"
    }
    setMessages(prev => [...prev, newMessage]);
    setError(null);
    try {
      await chatService.sendMessage(chatId, content);
      setMessages(prev => 
        prev.map(message => {
          if (message.id === newMessage.id) {
            return {...message, status: "sent"}
          }
          return message;
        })
      )
      setChats(prev => sortChats(
        prev.map(chat => {
          if (chat.id === chatId) {
            return {...chat, lastMessage: content, lastMessageAt: now}
          } 
          return chat;
        })
      ));
    } catch (err) {
      setMessages(prev => 
        prev.map(message => {
          if (message.id === newMessage.id) {
            return {...message, status: "failed"}
          }
          return message;
        })
      )
      if (err instanceof Error) {
        setError(err.message);
      } else {
        setError("Something went wrong");
      }
    } 
  } 

  async function handleRetry(messageId: string) {
    const now = new Date().toISOString();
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
    setError(null);
    try {
      await chatService.sendMessage(chatId, content);
      setMessages(prev => 
        prev.map(message => {
          if (message.id === messageId) {
            return {...message, status: "sent"}
          }
          return message;
        })
      )
      setChats(prev => sortChats(
        prev.map(chat => {
          if (chat.id === chatId) {
            return {...chat, lastMessage: content, lastMessageAt: now}
          } 
          return chat;
        })
      ));
    } catch (err) {
      setMessages(prev => 
        prev.map(message => {
          if (message.id === messageId) {
            return {...message, status: "failed"}
          }
          return message;
        })
      )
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
      <div className="chat-list">
        <ChatList chats={chats} activeChatId={activeChatId} onSelectChat={handleSelectChat}/>
      </div>
      <div className="chat-window">
        <ChatWindow activeChatId={activeChatId} messages={messages} onSendMessage={handleSendMessage} onRetry={handleRetry}/>
      </div>
    </div>
  )
};