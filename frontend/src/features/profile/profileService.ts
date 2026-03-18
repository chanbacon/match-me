import apiClient from "../../shared/api/apiClient";
import type { ProfileData, UpdateProfileRequest } from "../../shared/types/user";

export async function getMyProfile(): Promise<ProfileData | null> {
  try {
    const res = await apiClient.get<ProfileData>("/me/profile");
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
  const res = await apiClient.put<ProfileData>("/me/profile", data);
  return res.data;
}

export async function uploadMyAvatar(file: File) {
  const formData = new FormData();
  formData.append("file", file);

  const res = await apiClient.post("/me/avatar", formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });

  return res.data;
}