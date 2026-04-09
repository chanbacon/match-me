import { useEffect, useState } from "react";
import RecommendationsCard from "./components/RecommendationCard";
import {
  getRecommendations,
  sendConnectionRequest,
  type RecommendationUser,
} from "./recommendationsService";

import Loader from "../../shared/ui/Loader";
import "./RecommendationsPage.css";

export default function RecommendationsPage() {
  const [recommendations, setRecommendations] = useState<RecommendationUser[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    loadRecommendations();
  }, []);

  async function loadRecommendations() {
    try {
      setIsLoading(true);

      const data = await getRecommendations();

      // kui backend tühi → fallback
      if (data.length === 0) {
        setRecommendations([
          { id: "1", name: "Annabel", profilePictureUrl: null },
          { id: "2", name: "Tauro", profilePictureUrl: null },
          { id: "3", name: "Mirjam", profilePictureUrl: null },
        ]);
      } else {
        setRecommendations(data);
      }
    } catch (err) {
      console.error(err);

      // fallback kui backend error
      setRecommendations([
        { id: "1", name: "Annabel", profilePictureUrl: null },
        { id: "2", name: "Tauro", profilePictureUrl: null },
        { id: "3", name: "Mirjam", profilePictureUrl: null },
      ]);
    } finally {
      setIsLoading(false);
    }
  }

  async function handleConnect(receiverId: string) {
    try {
      await sendConnectionRequest(receiverId);
    } catch (err) {
      console.error(err);
    }
  }

  if (isLoading) {
    return (
      <main className="recommendations-page">
        <div className="recommendations-page__loading">
          <Loader />
          <p>Loading recommendations...</p>
        </div>
      </main>
    );
  }

  return (
    <main className="recommendations-page">
      <section className="recommendations-page__hero">
        <p className="recommendations-page__badge">Smart matching</p>
        <h1 className="recommendations-page__title">Recommendations</h1>
        <p className="recommendations-page__description">
          Discover people who match your travel style and route.
        </p>
      </section>

      <section className="recommendations-page__grid">
        {recommendations.map((recommendation) => (
          <RecommendationsCard
            key={recommendation.id}
            recommendation={recommendation}
            onConnect={handleConnect}
          />
        ))}
      </section>
    </main>
  );
}