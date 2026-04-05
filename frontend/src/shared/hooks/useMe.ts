import { useEffect, useState } from "react";
import apiClient from "../api/apiClient";

export type MeProfile = {
  id: string;
  aboutMe?: string | null;
};

export function useMe() {
  const [me, setMe] = useState<MeProfile | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    async function loadMe() {
      try {
        setIsLoading(true);
        setError(null);

        const res = await apiClient.get<MeProfile>("/me/profile");
        setMe(res.data);
      } catch (err) {
        console.error(err);
        setMe(null);
        setError("Failed to load profile.");
      } finally {
        setIsLoading(false);
      }
    }

    loadMe();
  }, []);

  return { me, isLoading, error };
}