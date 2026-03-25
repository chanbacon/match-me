import { useEffect, useState } from "react";
import RecommendationsCard from "./components/RecommendationCard";
import {
  getRecommendations,
  sendConnectionRequest,
  type RecommendationUser,
} from "./recommendationsService";

export default function RecommendationsPage() {
  const [recommendations, setRecommendations] = useState<RecommendationUser[]>(
    []
  );
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    loadRecommendations();
  }, []);

  async function loadRecommendations() {
    try {
      setIsLoading(true);
      setError(null);
      const data = await getRecommendations();
      setRecommendations(data);
    } catch (err) {
      console.error(err);
      setError("Failed to load recommendations.");
    } finally {
      setIsLoading(false);
    }
  }

  async function handleConnect(receiverId: string) {
    await sendConnectionRequest(receiverId);
  }

  if (isLoading) {
    return <p>Loading recommendations...</p>;
  }

  if (error) {
    return <p role="alert">{error}</p>;
  }

  if (recommendations.length === 0) {
    return <p>No recommendations available right now.</p>;
  }

  return (
    <section>
      <h1>Recommendations</h1>

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "repeat(auto-fit, minmax(240px, 1fr))",
          gap: 16,
        }}
      >
        {recommendations.map((recommendation) => (
          <RecommendationsCard
            key={recommendation.id}
            recommendation={recommendation}
            onConnect={handleConnect}
          />
        ))}
      </div>
    </section>
  );
}