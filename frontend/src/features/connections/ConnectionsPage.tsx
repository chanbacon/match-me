import { useEffect, useState } from "react";
import ConnectionCard from "./components/ConnectionCard";
import {
  disconnectConnection,
  getConnectionCards,
  type ConnectionCardData,
} from "./connectionsService";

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
  const [error, setError] = useState<string | null>(null);

  const currentUserId = getCurrentUserIdFromToken();

  useEffect(() => {
    loadConnections();
  }, []);

  async function loadConnections() {
    try {
      setIsLoading(true);
      setError(null);
      const data = await getConnectionCards(currentUserId);
      setConnections(data);
    } catch (err) {
      console.error(err);
      setError("Failed to load connections.");
    } finally {
      setIsLoading(false);
    }
  }

  async function handleDisconnect(connectionId: string) {
    await disconnectConnection(connectionId);
    await loadConnections();
  }

  if (isLoading) {
    return <p>Loading connections...</p>;
  }

  if (error) {
    return <p role="alert">{error}</p>;
  }

  if (connections.length === 0) {
    return <p>No connections yet.</p>;
  }

  return (
    <section>
      <h1>Connections</h1>

      <div style={{ display: "grid", gap: 12 }}>
        {connections.map((connection) => (
          <ConnectionCard
            key={connection.id}
            connection={connection}
            currentUserId={currentUserId}
            onDisconnect={handleDisconnect}
          />
        ))}
      </div>
    </section>
  );
}