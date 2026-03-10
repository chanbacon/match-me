import { useEffect, useState } from "react";
import ProfileForm from "./components/ProfileForm";
import AvatarUpload from "./components/AvatarUpload";
import { getMyProfile, updateMyProfile } from "./profileService";
import type { ProfileData } from "../../shared/types/user";

export default function ProfilePage() {
  const [profile, setProfile] = useState<ProfileData | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadProfile() {
      const data = await getMyProfile();
      setProfile(data);
      setLoading(false);
    }

    loadProfile();
  }, []);

  async function handleSave(updatedData: ProfileData) {
    const updated = await updateMyProfile(updatedData);
    setProfile(updated);
  }

  if (loading) return <div>Loading profile...</div>;
  if (!profile) return <div>Profile not found.</div>;

  return (
    <div>
      <h1>My Profile</h1>

      <AvatarUpload avatarUrl={profile.profilePictureUrl} />

      <ProfileForm profile={profile} onSave={handleSave} />
    </div>
  );
}