import apiClient from "../../shared/api/apiClient";
import type { ProfileData } from "../../shared/types/user";

export type UserDetails = {
  id: string;
  name: string;
  profilePictureUrl: string | null;
  profileId?: string | null;
  bioId?: string | null;
  preferenceId?: string | null;
};

type UserResponse = {
  id: string;
  name?: string | null;
  profilePictureUri?: string | null;
  profileId?: string | null;
  bioId?: string | null;
  preferenceId?: string | null;
};

function toImageUrl(profilePictureUri?: string | null) {
  return profilePictureUri
    ? import.meta.env.VITE_API_URL + `/api/images/${profilePictureUri}`
    : null;
}

export async function getUserDetails(userId: string): Promise<UserDetails> {
  const res = await apiClient.get<UserResponse>(`/users/${userId}`);

  return {
    id: res.data.id,
    name: res.data.name ?? "Unknown user",
    profilePictureUrl: toImageUrl(res.data.profilePictureUri),
    profileId: res.data.profileId ?? null,
    bioId: res.data.bioId ?? null,
    preferenceId: res.data.preferenceId ?? null,
  };
}

export async function getUserProfile(
  userId: string
): Promise<ProfileData | null> {
  try {
    const res = await apiClient.get<ProfileData>(`/users/${userId}/profile`);
    return res.data;
  } catch (error: any) {
    if (error.response?.status === 404) {
      return null;
    }
    throw error;
  }
}
