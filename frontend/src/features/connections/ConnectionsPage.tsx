import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import ConnectionCard from "./components/ConnectionCard";
import {
  disconnectConnection,
  getConnectionCards,
  type ConnectionCardData,
} from "./connectionsService";

import { getChatByOtherUserId, createChat } from "../chat/chatService";

import Loader from "../../shared/ui/Loader";
import { useAuth } from "../../app/providers/AuthContext";
import "./ConnectionsPage.css";

export default function ConnectionsPage() {
  const [connections, setConnections] = useState<ConnectionCardData[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  const { me, isLoading: isAuthLoading } = useAuth();
  const currentUserId = me?.id ?? "";
  const navigate = useNavigate();

  useEffect(() => {
    if (isAuthLoading) return;
    loadConnections();
  }, [currentUserId, isAuthLoading]);

  async function loadConnections() {
    try {
      setIsLoading(true);

      const data = currentUserId
        ? await getConnectionCards(currentUserId)
        : [];
      setConnections(
        data.filter((connection) => connection.status === "Accepted")
      );
    } catch (err) {
      console.error(err);
      setConnections([]);
    } finally {
      setIsLoading(false);
    }
  }

  async function handleDisconnect(connectionId: string) {
    try {
      await disconnectConnection(connectionId);
      await loadConnections();
    } catch (err) {
      console.error(err);
    }
  }

  async function handleOpenChat(otherUserId: string) {
    try {
      let chat = await getChatByOtherUserId(otherUserId);
      if (!chat) {
        chat = await createChat(otherUserId);
      }
      navigate("/chats", { state: {chatId: chat.id} });
    } catch (err) {
      console.error(err);
    }
  }

  if (isLoading || isAuthLoading) {
    return (
      <main className="connections-page">
        <div className="connections-page__loading">
          <Loader />
          <p>Loading connections...</p>
        </div>
      </main>
    );
  }

  return (
    <main className="connections-page">
      <section className="connections-page__hero">
        <p className="connections-page__badge">Your network</p>
        <h1 className="connections-page__title">Connections</h1>
        <p className="connections-page__description">
          Manage the people you are already connected with and keep your
          ride-sharing network organized.
        </p>
      </section>

      <section className="connections-page__list">
        {connections.length === 0 ? (
          <div className="connections-page__empty">
            <h2 className="connections-page__empty-title">No connections yet</h2>
            <p className="connections-page__empty-description">
              Once you start connecting with people, they will appear here.
            </p>
          </div>
        ) : (
          connections.map((connection) => (
            <ConnectionCard
              key={connection.id}
              connection={connection}
              currentUserId={currentUserId}
              onDisconnect={handleDisconnect}
              onOpenChat={handleOpenChat}
            />
          ))
        )}
      </section>
    </main>
  );
}
