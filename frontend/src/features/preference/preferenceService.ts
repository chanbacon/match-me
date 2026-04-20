import apiClient from "../../shared/api/apiClient";
import { getStoredToken } from "../../shared/auth/tokenStorage";
import type {
  PreferenceData,
  CreatePreferenceRequest,
  UpdatePreferenceRequest,
} from "../../shared/types/preference";

function getUserIdFromToken(): string {
  const token = getStoredToken();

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

function getPreferenceUrl(): string {
  const userId = getUserIdFromToken();
  return `/users/${userId}/preference`;
}

export async function getUserPreference(): Promise<PreferenceData | null> {
  try {
    const res = await apiClient.get<PreferenceData>(getPreferenceUrl());
    return res.data;
  } catch (error: any) {
    if (error.response?.status === 404 || error.response?.status === 501) {
      return null;
    }
    throw error;
  }
}

export async function createUserPreference(
  data: CreatePreferenceRequest
): Promise<PreferenceData> {
  const res = await apiClient.post<PreferenceData>(getPreferenceUrl(), data);
  return res.data;
}

export async function replaceUserPreference(
  data: CreatePreferenceRequest
): Promise<PreferenceData> {
  const res = await apiClient.put<PreferenceData>(getPreferenceUrl(), data);
  return res.data;
}

export async function updateUserPreference(
  data: UpdatePreferenceRequest
): Promise<PreferenceData> {
  const res = await apiClient.patch<PreferenceData>(getPreferenceUrl(), data);
  return res.data;
}
