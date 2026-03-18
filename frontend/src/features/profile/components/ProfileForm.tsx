import { useEffect, useState } from "react";
import type { ProfileData, UpdateProfileRequest } from "../../../shared/types/user";

type Props = {
  profile: ProfileData;
  onSave: (data: UpdateProfileRequest) => Promise<void>;
};

export default function ProfileForm({ profile, onSave }: Props) {
  const [aboutMe, setAboutMe] = useState(profile.aboutMe);
  const [isSaving, setIsSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    setAboutMe(profile.aboutMe);
  }, [profile]);

  async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setMessage(null);

    try {
      setIsSaving(true);
      await onSave({ aboutMe });
      setMessage("Profile saved successfully.");
    } catch (error) {
      console.error(error);
      setMessage("Failed to save profile.");
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      <h2>Profile Info</h2>

      <textarea
        name="aboutMe"
        placeholder="About me"
        value={aboutMe}
        onChange={(e) => setAboutMe(e.target.value)}
      />

      <button type="submit" disabled={isSaving}>
        {isSaving ? "Saving..." : "Save Profile"}
      </button>

      {message && <p>{message}</p>}
    </form>
  );
}