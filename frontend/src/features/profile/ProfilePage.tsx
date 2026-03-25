import { useEffect, useState } from "react";
import AvatarUpload from "./components/AvatarUpload";
import ProfileForm from "./components/ProfileForm";

import BioForm from "../bio/BioForm";
import {
  getUserBio,
  createUserBio,
  replaceUserBio,
} from "../bio/bioService";

import PreferenceForm from "../preference/PreferenceForm";
import {
  getUserPreference,
  createUserPreference,
  replaceUserPreference,
} from "../preference/preferenceService";

import {
  getMyProfile,
  createMyProfile,
  updateMyProfile,
  uploadMyAvatar,
  getCities,
  type CityData,
} from "./profileService";

import type { BioData, CreateBioRequest } from "../../shared/types/bio";
import type { ProfileData, UpdateProfileRequest } from "../../shared/types/user";
import type {
  PreferenceData,
  CreatePreferenceRequest,
} from "../../shared/types/preference";

export default function ProfilePage() {
  const [bio, setBio] = useState<BioData | null>(null);
  const [profile, setProfile] = useState<ProfileData | null>(null);
  const [preference, setPreference] = useState<PreferenceData | null>(null);
  const [cities, setCities] = useState<CityData[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    async function load() {
      try {
        const [bioData, profileData, preferenceData, citiesData] = await Promise.all([
          getUserBio(),
          getMyProfile(),
          getUserPreference(),
          getCities(),
        ]);

        setBio(bioData);
        setProfile(profileData);
        setPreference(preferenceData);
        setCities(citiesData);
      } catch (error) {
        console.error("Failed to load profile page data", error);
      } finally {
        setIsLoading(false);
      }
    }

    load();
  }, []);

  async function handleBioSave(data: CreateBioRequest) {
    try {
      if (!bio) {
        const created = await createUserBio(data);
        setBio(created);
      } else {
        const updated = await replaceUserBio(data);
        setBio(updated);
      }
    } catch (error) {
      console.error("Failed to save bio", error);
    }
  }

  async function handleProfileSave(data: UpdateProfileRequest) {
    try {
      if (!profile) {
        const created = await createMyProfile(data);
        setProfile(created);
      } else {
        const updated = await updateMyProfile(data);
        setProfile(updated);
      }
    } catch (error) {
      console.error("Failed to save profile", error);
    }
  }

  async function handlePreferenceSave(data: CreatePreferenceRequest) {
    try {
      if (!preference) {
        const created = await createUserPreference(data);
        setPreference(created);
      } else {
        const updated = await replaceUserPreference(data);
        setPreference(updated);
      }
    } catch (error) {
      console.error("Failed to save preference", error);
    }
  }

  async function handleAvatarUpload(file: File) {
    try {
      await uploadMyAvatar(file);
    } catch (error) {
      console.error("Failed to upload avatar", error);
    }
  }

  if (isLoading) return <div>Loading...</div>;

  return (
    <div>
      <h1>My Profile</h1>

      <AvatarUpload onUpload={handleAvatarUpload} />

      {profile ? (
        <ProfileForm profile={profile} onSave={handleProfileSave} />
      ) : (
        <div>
          <h2>Create Profile</h2>
          <button type="button" onClick={() => handleProfileSave({ aboutMe: "" })}>
            Initialize empty profile
          </button>
        </div>
      )}

      <BioForm bio={bio} cities={cities} onSave={handleBioSave} />

      <PreferenceForm preference={preference} onSave={handlePreferenceSave} />
    </div>
  );
}