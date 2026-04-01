import apiClient from "../../shared/api/apiClient";
import type {
  BioData,
  CreateBioRequest,
  UpdateBioRequest,
} from "../../shared/types/bio";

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

function getBioUrl(): string {
  const userId = getUserIdFromToken();
  return `/api/v1/users/${userId}/bio`;
}

export async function getUserBio(): Promise<BioData | null> {
  try {
    const res = await apiClient.get<BioData>(getBioUrl());
    return res.data;
  } catch (error: any) {
    if (error.response?.status === 404) {
      return null;
    }
    throw error;
  }
}

export async function createUserBio(
  data: CreateBioRequest
): Promise<BioData> {
  const res = await apiClient.post<BioData>(getBioUrl(), data);
  return res.data;
}

export async function replaceUserBio(
  data: CreateBioRequest
): Promise<BioData> {
  const res = await apiClient.put<BioData>(getBioUrl(), data);
  return res.data;
}

export async function updateUserBio(
  data: UpdateBioRequest
): Promise<BioData> {
  const res = await apiClient.patch<BioData>(getBioUrl(), data);
  return res.data;
}