import { useEffect, useState } from "react";
import ConnectionCard from "./components/ConnectionCard";
import {
  deleteConnection,
  getConnectionCards,
  getCurrentUserId,
  type ConnectionCardData,
} from "./connectionsService";

export default function ConnectionsPage() {
  const [connections, setConnections] = useState<ConnectionCardData[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const currentUserId = getCurrentUserId();

  useEffect(() => {
    loadConnections();
  }, []);

  async function loadConnections() {
    try {
      setIsLoading(true);
      setError(null);
      const data = await getConnectionCards();
      setConnections(data);
    } catch (err) {
      console.error(err);
      setError("Failed to load connections.");
    } finally {
      setIsLoading(false);
    }
  }

  async function handleDelete(connectionId: string) {
    await deleteConnection(connectionId);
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
            onDelete={handleDelete}
          />
        ))}
      </div>
    </section>
  );
}