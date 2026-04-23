import apiClient from "../../shared/api/apiClient";

export type RecommendationUser = {
  id: string;
  name: string;
  profilePictureUrl?: string | null;
};

type RecommendationResponse = {
  userId: string;
};

type UserGet = {
  id: string;
  name?: string | null;
  profilePictureUri?: string | null;
};

function getRecommendationsUrl(): string {
  return "/recommendations";
}

export async function getUserById(userId: string): Promise<RecommendationUser> {
  const res = await apiClient.get<UserGet>(`/users/${userId}`);

  return {
    id: res.data.id,
    name: res.data.name ?? "Unknown user",
    profilePictureUrl: res.data.profilePictureUri
      ? import.meta.env.VITE_API_URL + `/api/images/${res.data.profilePictureUri}`
      : null,
  };
}

export async function getRecommendations(): Promise<RecommendationUser[]> {
  const res = await apiClient.get<RecommendationResponse[]>(
    getRecommendationsUrl()
  );

  const uniqueIds = Array.from(
    new Set(
      res.data.map((recommendation) => recommendation.userId).filter(Boolean)
    )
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
  const res = await apiClient.post("/connections", {
    receiverId,
  });

  return res.data;
}
