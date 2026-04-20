import "./RecommendationCard.css";
import { useState } from "react";
import { Link } from "react-router-dom";
import type { RecommendationUser } from "../recommendationsService";

import Card from "../../../shared/ui/Card";
import Button from "../../../shared/ui/Button";
import Avatar from "../../../shared/ui/Avatar";

import "./RecommendationCard.css";

type Props = {
  recommendation: RecommendationUser;
  onConnect: (receiverId: string) => Promise<void>;
  onDismiss: (userId: string) => void;
};

export default function RecommendationsCard({
  recommendation,
  onConnect,
  onDismiss,
}: Props) {
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isSent, setIsSent] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleConnect() {
    try {
      setIsSubmitting(true);
      setError(null);
      await onConnect(recommendation.id);
      setIsSent(true);
    } catch (err) {
      console.error(err);
      setError("Connection request failed.");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <Card>
      <article className="recommendation-card">
        <div className="recommendation-card__top">
          <Avatar
            src={recommendation.profilePictureUrl}
            alt={recommendation.name}
            size={72}
          />

          <div className="recommendation-card__info">
            <h3 className="recommendation-card__name">
              <Link
                className="recommendation-card__profile-link"
                to={`/users/${recommendation.id}`}
              >
                {recommendation.name}
              </Link>
            </h3>
            <p className="recommendation-card__subtitle">
              Suggested match for your ride-sharing preferences
            </p>
          </div>
        </div>

        <div className="recommendation-card__actions">
          <Button
            type="button"
            variant="secondary"
            onClick={() => onDismiss(recommendation.id)}
            disabled={isSubmitting}
          >
            Dismiss
          </Button>

          <Button
            type="button"
            onClick={handleConnect}
            disabled={isSubmitting || isSent}
          >
            {isSent
              ? "Request sent"
              : isSubmitting
              ? "Sending..."
              : "Connect"}
          </Button>
        </div>

        {error && (
          <p className="recommendation-card__error" role="alert">
            {error}
          </p>
        )}
      </article>
    </Card>
  );
}
