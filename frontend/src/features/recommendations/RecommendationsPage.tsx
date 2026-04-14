import { useEffect, useState } from "react";
import RecommendationsCard from "./components/RecommendationCard";
import {
  getRecommendations,
  sendConnectionRequest,
  type RecommendationUser,
} from "./recommendationsService";

import Loader from "../../shared/ui/Loader";
import "./RecommendationsPage.css";

const DISMISSED_RECOMMENDATIONS_KEY = "dismissedRecommendationIds";
const SENT_REQUEST_RECOMMENDATIONS_KEY = "sentRequestRecommendationIds";

function getDismissedRecommendationIds(): string[] {
  try {
    const stored = localStorage.getItem(DISMISSED_RECOMMENDATIONS_KEY);
    if (!stored) return [];
    const parsed = JSON.parse(stored);
    return Array.isArray(parsed) ? parsed.filter((id): id is string => typeof id === "string") : [];
  } catch {
    return [];
  }
}

function saveDismissedRecommendationIds(ids: string[]) {
  localStorage.setItem(DISMISSED_RECOMMENDATIONS_KEY, JSON.stringify(ids));
}

function getSentRequestRecommendationIds(): string[] {
  try {
    const stored = localStorage.getItem(SENT_REQUEST_RECOMMENDATIONS_KEY);
    if (!stored) return [];
    const parsed = JSON.parse(stored);
    return Array.isArray(parsed)
      ? parsed.filter((id): id is string => typeof id === "string")
      : [];
  } catch {
    return [];
  }
}

function saveSentRequestRecommendationIds(ids: string[]) {
  localStorage.setItem(SENT_REQUEST_RECOMMENDATIONS_KEY, JSON.stringify(ids));
}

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
      const dismissedIds = new Set(getDismissedRecommendationIds());
      const sentRequestIds = new Set(getSentRequestRecommendationIds());
      const visibleRecommendations = data.filter(
        (recommendation) =>
          !dismissedIds.has(recommendation.id)
          && !sentRequestIds.has(recommendation.id)
      );

      setRecommendations(visibleRecommendations);
    } catch (err) {
      console.error(err);
      setRecommendations([]);
    } finally {
      setIsLoading(false);
    }
  }

  async function handleConnect(receiverId: string) {
    try {
      await sendConnectionRequest(receiverId);
      const nextSentRequestIds = Array.from(
        new Set([...getSentRequestRecommendationIds(), receiverId])
      );
      saveSentRequestRecommendationIds(nextSentRequestIds);
      setRecommendations((prev) =>
        prev.filter((recommendation) => recommendation.id !== receiverId)
      );
    } catch (err) {
      console.error(err);
    }
  }

  function handleDismiss(userId: string) {
    const nextDismissedIds = Array.from(
      new Set([...getDismissedRecommendationIds(), userId])
    );
    saveDismissedRecommendationIds(nextDismissedIds);
    setRecommendations((prev) =>
      prev.filter((recommendation) => recommendation.id !== userId)
    );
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
        {recommendations.length === 0 ? (
          <div className="recommendations-page__loading">
            <p>No recommendations available right now.</p>
          </div>
        ) : (
          recommendations.map((recommendation) => (
            <RecommendationsCard
              key={recommendation.id}
              recommendation={recommendation}
              onConnect={handleConnect}
              onDismiss={handleDismiss}
            />
          ))
        )}
      </section>
    </main>
  );
}
