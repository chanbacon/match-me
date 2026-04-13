import apiClient from "../../shared/api/apiClient";

export type RecommendationUser = {
  id: string;
  name: string;
  profilePictureUrl?: string | null;
};

type RecommendationResponse = {
  id: string;
};

type UserGet = {
  id: string;
  name?: string | null;
  profilePictureUrl?: string | null;
};

function getRecommendationsUrl(): string {
  return "/api/recommendations";
}

export async function getUserById(userId: string): Promise<RecommendationUser> {
  const res = await apiClient.get<UserGet>(`/api/users/${userId}`);

  return {
    id: res.data.id,
    name: res.data.name ?? "Unknown user",
    profilePictureUrl: res.data.profilePictureUrl ?? null,
  };
}

export async function getRecommendations(): Promise<RecommendationUser[]> {
  const res = await apiClient.get<RecommendationResponse[]>(
    getRecommendationsUrl()
  );

  const uniqueIds = Array.from(
    new Set(res.data.map((recommendation) => recommendation.id).filter(Boolean))
  );

  const users = await Promise.all(
    uniqueIds.map(async (id) => {
      try {
        return await getUserById(id);
      } catch {
        return null;
      }
    })
  );

  return users.filter((u): u is RecommendationUser => u !== null);
}

export async function sendConnectionRequest(receiverId: string) {
  const res = await apiClient.post("/api/connections", {
    receiverId,
  });

  return res.data;
}