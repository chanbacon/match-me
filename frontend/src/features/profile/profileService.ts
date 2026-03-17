import apiClient from "../../shared/api/apiClient";
import type { ProfileData } from "../../shared/types/user";

export async function getMyProfile(): Promise<ProfileData> {
  const res = await apiClient.get<ProfileData>("/me/profile");
  return res.data;
}

export async function updateMyProfile(
  data: ProfileData
): Promise<ProfileData> {
  const res = await apiClient.put<ProfileData>("/me/profile", data);
  return res.data;
}

export async function uploadMyAvatar(file: File): Promise<ProfileData> {
  const formData = new FormData();
  formData.append("file", file);

  const res = await apiClient.post<ProfileData>("/me/avatar", formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });

  return res.data;
}