import apiClient from "../../shared/api/apiClient";

export type RecommendationUser = {
  id: string;
  name: string;
  profilePictureUrl?: string | null;
};

type UserGet = {
  id: string;
  name?: string | null;
  profilePictureUrl?: string | null;
};

function getUserIdFromToken(): string {
  const token = localStorage.getItem("token");

  if (!token) throw new Error("Missing authentication token");

  try {
    const payload = token.split(".")[1];
    const decoded = JSON.parse(atob(payload));
    return decoded.sub;
  } catch {
    throw new Error("Invalid token");
  }
}

function getRecommendationsUrl(): string {
  const userId = getUserIdFromToken();
  return `/api/users/${userId}/recommendations`;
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
  const currentUserId = getUserIdFromToken();

  const res = await apiClient.get<string[]>(getRecommendationsUrl());

  const uniqueIds = Array.from(
    new Set(res.data.filter((id) => id && id !== currentUserId))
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
  const userId = getUserIdFromToken();

  const res = await apiClient.post(`/api/users/${userId}/connections`, {
    receiverId,
  });

  return res.data;
}