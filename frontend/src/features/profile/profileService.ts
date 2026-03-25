import apiClient from "../../shared/api/apiClient";
import type { ProfileData, UpdateProfileRequest } from "../../shared/types/user";

export type CityData = {
  id: string;
  name: string;
  latitude: string;
  longitude: string;
};

function getUserIdFromToken(): string {
  const token = localStorage.getItem("token");

  if (!token) {
    throw new Error("Missing authentication token");
  }

  try {
    const payload = token.split(".")[1];
    if (!payload) {
      throw new Error("Invalid token");
    }

    const base64 = payload.replace(/-/g, "+").replace(/_/g, "/");
    const decoded = JSON.parse(atob(base64));

    if (!decoded.sub) {
      throw new Error("Token subject is missing");
    }

    return decoded.sub;
  } catch {
    throw new Error("Failed to decode authentication token");
  }
}

function getProfileUrl(): string {
  const userId = getUserIdFromToken();
  return `/api/v1/users/${userId}/profile`;
}

export async function getMyProfile(): Promise<ProfileData | null> {
  try {
    const res = await apiClient.get<ProfileData>(getProfileUrl());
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
  const res = await apiClient.post<ProfileData>(getProfileUrl(), data);
  return res.data;
}

export async function updateMyProfile(
  data: UpdateProfileRequest
): Promise<ProfileData> {
  const res = await apiClient.put<ProfileData>(getProfileUrl(), data);
  return res.data;
}

export async function getCities(): Promise<CityData[]> {
  const res = await apiClient.get<CityData[]>("/api/v1/cities");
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