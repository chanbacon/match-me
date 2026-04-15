import "./ConnectionCard.css";
import { useState } from "react";
import { Link } from "react-router-dom";
import type { ConnectionCardData } from "../connectionsService";

import Avatar from "../../../shared/ui/Avatar";
import Badge from "../../../shared/ui/Badge";
import Button from "../../../shared/ui/Button";
import Card from "../../../shared/ui/Card";
import "./ConnectionCard.css";

type Props = {
  connection: ConnectionCardData;
  currentUserId: string;
  onAccept?: (connectionId: string) => Promise<void>;
  onReject?: (connectionId: string) => Promise<void>;
  onDisconnect?: (connectionId: string) => Promise<void>;
  onOpenChat?: (otherUserId: string) => Promise<void>;
};

export default function ConnectionCard({
  connection,
  currentUserId,
  onAccept,
  onReject,
  onDisconnect,
  onOpenChat,
}: Props) {
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const isReceiver = connection.receiverId === currentUserId;
  const showActions = connection.status === "Pending" && isReceiver;

  function getStatusVariant(status: ConnectionCardData["status"]) {
    switch (status) {
      case "Accepted":
        return "success";
      case "Pending":
        return "warning";
      case "Rejected":
      case "Disconnected":
      default:
        return "secondary";
    }
  }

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
    <Card>
      <article className="connection-card">
        <div className="connection-card__main">
          <div className="connection-card__top">
            <Avatar
              src={connection.otherUser.profilePictureUrl}
              alt={connection.otherUser.name}
              size={72}
            />

            <div className="connection-card__info">
              <h3 className="connection-card__name">
                <Link
                  className="connection-card__profile-link"
                  to={`/users/${connection.otherUser.id}`}
                >
                  {connection.otherUser.name}
                </Link>
              </h3>

              <div className="connection-card__meta">
                <Badge variant={getStatusVariant(connection.status)}>
                  {connection.status}
                </Badge>
              </div>
            </div>
          </div>

          <div className="connection-card__actions">
            {showActions && (
              <>
                <Button
                  type="button"
                  onClick={() => handleAction(onAccept)}
                  disabled={isSubmitting}
                >
                  {isSubmitting ? "Processing..." : "Accept"}
                </Button>

                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => handleAction(onReject)}
                  disabled={isSubmitting}
                >
                  Reject
                </Button>
              </>
            )}

            {!showActions && connection.status === "Accepted" && onOpenChat && (
              <Button
                type="button"
                variant="secondary"
                onClick={() => onOpenChat(connection.otherUser.id)}
                disabled={isSubmitting}
              >
                {isSubmitting ? "Processing..." : "Open Chat"}
              </Button>
            )}

            {!showActions && onDisconnect && (
              <Button
                type="button"
                variant="secondary"
                onClick={handleDisconnect}
                disabled={isSubmitting}
              >
                {isSubmitting ? "Processing..." : "Disconnect"}
              </Button>
            )}
          </div>
        </div>

        {error && (
          <p className="connection-card__error" role="alert">
            {error}
          </p>
        )}
      </article>
    </Card>
  );
}
