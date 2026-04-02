import apiClient from "../../shared/api/apiClient";
import type {
  PreferenceData,
  CreatePreferenceRequest,
  UpdatePreferenceRequest,
} from "../../shared/types/preference";

const PREFERENCE_URL = "/me/preference";

export async function getUserPreference(): Promise<PreferenceData | null> {
  try {
    const res = await apiClient.get<PreferenceData>(PREFERENCE_URL);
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
  const res = await apiClient.post<PreferenceData>(PREFERENCE_URL, data);
  return res.data;
}

export async function replaceUserPreference(
  data: CreatePreferenceRequest
): Promise<PreferenceData> {
  const res = await apiClient.put<PreferenceData>(PREFERENCE_URL, data);
  return res.data;
}

export async function updateUserPreference(
  data: UpdatePreferenceRequest
): Promise<PreferenceData> {
  const res = await apiClient.patch<PreferenceData>(PREFERENCE_URL, data);
  return res.data;
}