import { useState } from "react";
import type { ConnectionCardData } from "../connectionsService";

type Props = {
  connection: ConnectionCardData;
  currentUserId: string;
  onAccept?: (connectionId: string) => Promise<void>;
  onReject?: (connectionId: string) => Promise<void>;
  onDisconnect?: (connectionId: string) => Promise<void>;
};

const DEFAULT_IMAGE = "/images/default.jpg";

export default function ConnectionCard({
  connection,
  currentUserId,
  onAccept,
  onReject,
  onDisconnect,
}: Props) {
  const [imageSrc, setImageSrc] = useState(
    connection.otherUser.profilePictureUrl || DEFAULT_IMAGE
  );
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const isReceiver = connection.receiverId === currentUserId;
  const showActions = connection.status === "Pending" && isReceiver;

  async function handleAction(
    action?: (connectionId: string) => Promise<void>
  ) {
    if (!action) return;

    try {
      setIsSubmitting(true);
      setError(null);
      await action(connection.id);
    } catch (err) {
      console.error(err);
      setError("Action failed.");
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handleDisconnect() {
    if (!onDisconnect) return;

    try {
      setIsSubmitting(true);
      setError(null);
      await onDisconnect(connection.id);
    } catch (err) {
      console.error(err);
      setError("Could not disconnect.");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <article
      style={{
        border: "1px solid #ddd",
        borderRadius: 12,
        padding: 16,
        display: "flex",
        gap: 16,
        alignItems: "center",
      }}
    >
      <img
        src={imageSrc}
        alt={connection.otherUser.name}
        onError={() => setImageSrc(DEFAULT_IMAGE)}
        style={{
          width: 72,
          height: 72,
          objectFit: "cover",
          borderRadius: "50%",
          flexShrink: 0,
        }}
      />

      <div style={{ flex: 1 }}>
        <h3 style={{ margin: 0 }}>{connection.otherUser.name}</h3>
        <p style={{ margin: "8px 0 0" }}>Status: {connection.status}</p>
      </div>

      <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
        {showActions && (
          <>
            <button
              type="button"
              onClick={() => handleAction(onAccept)}
              disabled={isSubmitting}
            >
              Accept
            </button>

            <button
              type="button"
              onClick={() => handleAction(onReject)}
              disabled={isSubmitting}
            >
              Reject
            </button>
          </>
        )}

        {!showActions && onDisconnect && (
          <button
            type="button"
            onClick={handleDisconnect}
            disabled={isSubmitting}
          >
            Disconnect
          </button>
        )}
      </div>

      {error && <p role="alert">{error}</p>}
    </article>
  );
}