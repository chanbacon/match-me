import { useEffect, useState } from "react";
import ProfileForm from "./components/ProfileForm";
import AvatarUpload from "./components/AvatarUpload";
import { getMyProfile, updateMyProfile } from "./profileService";

export default function ProfilePage() {
  const [profile, setProfile] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadProfile() {
      const data = await getMyProfile();
      setProfile(data);
      setLoading(false);
    }

    loadProfile();
  }, []);

  if (loading) return <div>Loading profile...</div>;

  async function handleSave(updatedData: any) {
    const updated = await updateMyProfile(updatedData);
    setProfile(updated);
  }

  return (
    <div>
      <h1>My Profile</h1>

      <AvatarUpload avatarUrl={profile.profilePictureUrl} />

      <ProfileForm profile={profile} onSave={handleSave} />
    </div>
  );
}