import { useEffect, useState } from "react";
import RecommendationsCard from "./components/RecommendationCard";
import {
  getRecommendations,
  sendConnectionRequest,
  type RecommendationUser,
} from "./recommendationsService";

import Loader from "../../shared/ui/Loader";
import { useAuth } from "../../app/providers/AuthContext";
import "./RecommendationsPage.css";
import PageContainer from "../../shared/ui/PageContainer";

function getDismissedRecommendationsKey(userId: string) {
  return `dismissedRecommendationIds:${userId}`;
}

function getSentRequestsKey(userId: string) {
  return `sentRequestRecommendationIds:${userId}`;
}

function getDismissedRecommendationIds(userId: string): string[] {
  try {
    const stored = localStorage.getItem(getDismissedRecommendationsKey(userId));
    if (!stored) return [];
    const parsed = JSON.parse(stored);
    return Array.isArray(parsed) ? parsed.filter((id): id is string => typeof id === "string") : [];
  } catch {
    return [];
  }
}

function saveDismissedRecommendationIds(userId: string, ids: string[]) {
  localStorage.setItem(getDismissedRecommendationsKey(userId), JSON.stringify(ids));
}

function getSentRequestRecommendationIds(userId: string): string[] {
  try {
    const stored = localStorage.getItem(getSentRequestsKey(userId));
    if (!stored) return [];
    const parsed = JSON.parse(stored);
    return Array.isArray(parsed)
      ? parsed.filter((id): id is string => typeof id === "string")
      : [];
  } catch {
    return [];
  }
}

function saveSentRequestRecommendationIds(userId: string, ids: string[]) {
  localStorage.setItem(getSentRequestsKey(userId), JSON.stringify(ids));
}

export default function RecommendationsPage() {
  const [recommendations, setRecommendations] = useState<RecommendationUser[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const { me, isLoading: isAuthLoading } = useAuth();
  const currentUserId = me?.id ?? "";

  useEffect(() => {
    if (isAuthLoading || !currentUserId) return;
    loadRecommendations();
  }, [currentUserId, isAuthLoading]);

  async function loadRecommendations() {
    try {
      setIsLoading(true);

      const data = await getRecommendations();
      const dismissedIds = new Set(getDismissedRecommendationIds(currentUserId));
      const sentRequestIds = new Set(getSentRequestRecommendationIds(currentUserId));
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
        new Set([...getSentRequestRecommendationIds(currentUserId), receiverId])
      );
      saveSentRequestRecommendationIds(currentUserId, nextSentRequestIds);
      setRecommendations((prev) =>
        prev.filter((recommendation) => recommendation.id !== receiverId)
      );
    } catch (err) {
      console.error(err);
    }
  }

  function handleDismiss(userId: string) {
    const nextDismissedIds = Array.from(
      new Set([...getDismissedRecommendationIds(currentUserId), userId])
    );
    saveDismissedRecommendationIds(currentUserId, nextDismissedIds);
    setRecommendations((prev) =>
      prev.filter((recommendation) => recommendation.id !== userId)
    );
  }

  if (isLoading || isAuthLoading) {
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
    <PageContainer>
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
    </PageContainer>
  );
}
