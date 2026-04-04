import { useEffect, useState } from "react";
import ConnectionCard from "./components/ConnectionCard";
import {
  acceptConnection,
  getConnectionCards,
  rejectConnection,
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

export default function ConnectionRequestPage() {
  const [requests, setRequests] = useState<ConnectionCardData[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const currentUserId = getCurrentUserIdFromToken();

  useEffect(() => {
    loadRequests();
  }, []);

  async function loadRequests() {
    try {
      setIsLoading(true);
      setError(null);

      const data = await getConnectionCards(currentUserId);
      const incomingPending = data.filter(
        (connection) =>
          connection.status === "Pending" &&
          connection.receiverId === currentUserId
      );

      setRequests(incomingPending);
    } catch (err) {
      console.error(err);
      setError("Failed to load connection requests.");
    } finally {
      setIsLoading(false);
    }
  }

  async function handleAccept(connectionId: string) {
    await acceptConnection(connectionId);
    await loadRequests();
  }

  async function handleReject(connectionId: string) {
    await rejectConnection(connectionId);
    await loadRequests();
  }

  if (isLoading) {
    return <p>Loading connection requests...</p>;
  }

  if (error) {
    return <p role="alert">{error}</p>;
  }

  if (requests.length === 0) {
    return <p>No pending requests.</p>;
  }

  return (
    <section>
      <h1>Connection Requests</h1>

      <div style={{ display: "grid", gap: 12 }}>
        {requests.map((connection) => (
          <ConnectionCard
            key={connection.id}
            connection={connection}
            currentUserId={currentUserId}
            onAccept={handleAccept}
            onReject={handleReject}
          />
        ))}
      </div>
    </section>
  );
}