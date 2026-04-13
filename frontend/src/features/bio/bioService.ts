import apiClient from "../../shared/api/apiClient";
import type {
  BioData,
  CreateBioRequest,
  UpdateBioRequest,
} from "../../shared/types/bio";

const BIO_URL = "/me/bio";

export async function getUserBio(): Promise<BioData | null> {
  try {
    const res = await apiClient.get<BioData>(BIO_URL);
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
  const res = await apiClient.post<BioData>(BIO_URL, data);
  return res.data;
}

export async function replaceUserBio(
  data: CreateBioRequest
): Promise<BioData> {
  const res = await apiClient.put<BioData>(BIO_URL, data);
  return res.data;
}

export async function updateUserBio(
  data: UpdateBioRequest
): Promise<BioData> {
  const res = await apiClient.patch<BioData>(BIO_URL, data);
  return res.data;
}