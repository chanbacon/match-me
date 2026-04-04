import { useState } from "react";
import type { RecommendationUser } from "../recommendationsService";

type Props = {
  recommendation: RecommendationUser;
  onConnect: (receiverId: string) => Promise<void>;
};

const DEFAULT_IMAGE = "/images/default.jpg";

export default function RecommendationsCard({
  recommendation,
  onConnect,
}: Props) {
  const [imageSrc, setImageSrc] = useState(
    recommendation.profilePictureUrl || DEFAULT_IMAGE
  );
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
    <article
      style={{
        border: "1px solid #ddd",
        borderRadius: 12,
        padding: 16,
        display: "flex",
        flexDirection: "column",
        gap: 12,
      }}
    >
      <img
        src={imageSrc}
        alt={recommendation.name}
        onError={() => setImageSrc(DEFAULT_IMAGE)}
        style={{
          width: "100%",
          maxWidth: 240,
          aspectRatio: "1 / 1",
          objectFit: "cover",
          borderRadius: 12,
        }}
      />

      <div>
        <h3 style={{ margin: 0 }}>{recommendation.name}</h3>
      </div>

      <button
        type="button"
        onClick={handleConnect}
        disabled={isSubmitting || isSent}
      >
        {isSent ? "Request sent" : isSubmitting ? "Sending..." : "Connect"}
      </button>

      {error && <p role="alert">{error}</p>}
    </article>
  );
}