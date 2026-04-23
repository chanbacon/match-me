import "./ConnectionRequestPage.css";
import { useEffect, useState } from "react";
import ConnectionCard from "./components/ConnectionCard";
import {
  acceptConnection,
  getConnectionCards,
  rejectConnection,
  type ConnectionCardData,
} from "./connectionsService";

import Loader from "../../shared/ui/Loader";
import { useAuth } from "../../app/providers/AuthContext";
import "./ConnectionRequestPage.css";
import PageContainer from "../../shared/ui/PageContainer";

export default function ConnectionRequestPage() {
  const [requests, setRequests] = useState<ConnectionCardData[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const { me, isLoading: isAuthLoading } = useAuth();
  const currentUserId = me?.id ?? "";

  useEffect(() => {
    if (isAuthLoading) return;
    loadRequests();
  }, [currentUserId, isAuthLoading]);

  async function loadRequests() {
    try {
      setIsLoading(true);
      setError(null);

      const data = currentUserId ? await getConnectionCards(currentUserId) : [];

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
    try {
      await acceptConnection(connectionId);
      await loadRequests();
    } catch (err) {
      console.error(err);
    }
  }

  async function handleReject(connectionId: string) {
    try {
      await rejectConnection(connectionId);
      await loadRequests();
    } catch (err) {
      console.error(err);
    }
  }

  if (isLoading || isAuthLoading) {
    return (
      <main className="connection-request-page">
        <div className="connection-request-page__loading">
          <Loader />
          <p>Loading connection requests...</p>
        </div>
      </main>
    );
  }

  if (error) {
    return (
      <main className="connection-request-page">
        <section className="connection-request-page__list">
          <div className="connection-request-page__empty">
            <h2 className="connection-request-page__empty-title">
              Could not load requests
            </h2>
            <p className="connection-request-page__empty-description">
              {error}
            </p>
          </div>
        </section>
      </main>
    );
  }

  return (
    <PageContainer>
      <main className="connection-request-page">
        <section className="connection-request-page__hero">
          <p className="connection-request-page__badge">Pending requests</p>
          <h1 className="connection-request-page__title">Connection Requests</h1>
          <p className="connection-request-page__description">
            Review incoming ride-sharing requests and decide who you want to
            connect with.
          </p>
        </section>

        <section className="connection-request-page__list">
          {requests.length === 0 ? (
            <div className="connection-request-page__empty">
              <h2 className="connection-request-page__empty-title">
                No pending requests
              </h2>
              <p className="connection-request-page__empty-description">
                New incoming connection requests will appear here.
              </p>
            </div>
          ) : (
            requests.map((connection) => (
              <ConnectionCard
                key={connection.id}
                connection={connection}
                currentUserId={currentUserId}
                onAccept={handleAccept}
                onReject={handleReject}
              />
            ))
          )}
        </section>
      </main>
    </PageContainer>
  );
}
