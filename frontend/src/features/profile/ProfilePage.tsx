import { useEffect, useState } from "react";
import AvatarUpload from "./components/AvatarUpload";
import ProfileForm from "./components/ProfileForm";

import BioForm from "../bio/components/BioForm";
import {
  getUserBio,
  createUserBio,
  replaceUserBio,
} from "../bio/bioService";

import {
  getMyProfile,
  updateMyProfile,
  uploadMyAvatar,
} from "./profileService";

import type { BioData, CreateBioRequest } from "../../shared/types/bio";
import type { ProfileData } from "../../shared/types/user";

export default function ProfilePage() {
  const [bio, setBio] = useState<BioData | null>(null);
  const [profile, setProfile] = useState<ProfileData | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    async function load() {
      try {
        const [bioData, profileData] = await Promise.all([
          getUserBio(),
          getMyProfile(),
        ]);

        setBio(bioData);
        setProfile(profileData);
      } catch (e) {
        console.error(e);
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

  async function handleProfileSave(data: ProfileData) {
    try {
      const updated = await updateMyProfile(data);
      setProfile(updated);
    } catch (error) {
      console.error("Failed to save profile", error);
    }
  }

  async function handleAvatarUpload(file: File) {
    try {
      const updated = await uploadMyAvatar(file);
      setProfile(updated);
    } catch (error) {
      console.error("Failed to upload avatar", error);
    }
  }

  if (isLoading) return <div>Loading...</div>;
  if (!profile) return <div>Profile not found</div>;

  return (
    <div>
      <h1>My Profile</h1>

      <AvatarUpload
        avatarUrl={profile.profilePictureUrl}
        onUpload={handleAvatarUpload}
      />

      <ProfileForm profile={profile} onSave={handleProfileSave} />

      <BioForm bio={bio} onSave={handleBioSave} />
    </div>
  );
}