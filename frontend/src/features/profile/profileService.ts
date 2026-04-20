import apiClient from "../../shared/api/apiClient";
import type {
  ProfileData,
  UpdateProfileRequest,
  UpdateUserRequest,
  User,
} from "../../shared/types/user";

export type CityData = {
  id: string;
  name: string;
  latitude: number;
  longitude: number;
};

export async function getMyProfile(): Promise<ProfileData | null> {
  try {
    const res = await apiClient.get<ProfileData>("/profile");
    return res.data;
  } catch (error: any) {
    if (error.response?.status === 404) {
      return null;
    }
    throw error;
  }
}

export async function createMyProfile(
  data: UpdateProfileRequest
): Promise<ProfileData> {
  const res = await apiClient.post<ProfileData>("/me/profile", data);
  return res.data;
}

export async function updateMyProfile(
  data: UpdateProfileRequest
): Promise<ProfileData> {
  const res = await apiClient.patch<ProfileData>("/me/profile", data);
  return res.data;
}

export async function updateMyUser(data: UpdateUserRequest): Promise<User> {
  const res = await apiClient.patch<User>("/me", data);
  return res.data;
}

export async function uploadMyAvatar(file: File) {
  const formData = new FormData();
  formData.append("file", file);

  const res = await apiClient.post("/me/profilePicture", formData);
  return res.data;
}

export async function deleteMyAvatar() {
  const res = await apiClient.delete("/me/profilePicture");
  return res.data;
}

// See endpoint vajab backendi järgi veel kinnitamist
export async function getCities(): Promise<CityData[]> {
  const res = await apiClient.get<CityData[]>("/cities");
  return res.data;
}
