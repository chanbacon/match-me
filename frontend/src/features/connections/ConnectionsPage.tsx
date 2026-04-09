import { useEffect, useState } from "react";
import ConnectionCard from "./components/ConnectionCard";
import {
  disconnectConnection,
  getConnectionCards,
  type ConnectionCardData,
} from "./connectionsService";

import Loader from "../../shared/ui/Loader";
import "./ConnectionsPage.css";

function getCurrentUserIdFromToken(): string {
  const token = localStorage.getItem("token");

  if (!token) return "";

  try {
    const payload = token.split(".")[1];
    const decoded = JSON.parse(atob(payload));
    return decoded.sub ?? "";
  } catch {
    return "";
  }
}

export default function ConnectionsPage() {
  const [connections, setConnections] = useState<ConnectionCardData[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  const currentUserId = getCurrentUserIdFromToken();

  useEffect(() => {
    loadConnections();
  }, []);

  async function loadConnections() {
    try {
      setIsLoading(true);

      const data = currentUserId
        ? await getConnectionCards(currentUserId)
        : [];

      if (data.length === 0) {
        setConnections([
          {
            id: "1",
            initiatorId: "me",
            receiverId: "2",
            status: "Accepted",
            initiatedAt: new Date().toISOString(),
            acceptedAt: new Date().toISOString(),
            rejectedAt: null,
            otherUser: {
              id: "2",
              name: "Kairit",
              profilePictureUrl: null,
            },
          },
          {
            id: "2",
            initiatorId: "me",
            receiverId: "3",
            status: "Accepted",
            initiatedAt: new Date().toISOString(),
            acceptedAt: new Date().toISOString(),
            rejectedAt: null,
            otherUser: {
              id: "3",
              name: "Markus",
              profilePictureUrl: null,
            },
          },
        ]);
      } else {
        setConnections(data);
      }
    } catch (err) {
      console.error(err);

      setConnections([
        {
          id: "1",
          initiatorId: "me",
          receiverId: "2",
          status: "Accepted",
          initiatedAt: new Date().toISOString(),
          acceptedAt: new Date().toISOString(),
          rejectedAt: null,
          otherUser: {
            id: "2",
            name: "Kairit",
            profilePictureUrl: null,
          },
        },
        {
          id: "2",
          initiatorId: "me",
          receiverId: "3",
          status: "Accepted",
          initiatedAt: new Date().toISOString(),
          acceptedAt: new Date().toISOString(),
          rejectedAt: null,
          otherUser: {
            id: "3",
            name: "Markus",
            profilePictureUrl: null,
          },
        },
      ]);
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

  if (isLoading) {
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
              currentUserId={currentUserId || "me"}
              onDisconnect={handleDisconnect}
            />
          ))
        )}
      </section>
    </main>
  );
}