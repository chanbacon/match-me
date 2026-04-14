import { useEffect, useState } from "react";
import type { ProfileData, UpdateProfileRequest } from "../../../shared/types/user";
import Button from "../../../shared/ui/Button";
import "./ProfileForm.css";

type Props = {
  profile: ProfileData;
  onSave: (data: UpdateProfileRequest) => Promise<void>;
  isNew?: boolean;
};

export default function ProfileForm({ profile, onSave, isNew = false }: Props) {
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
    <form className="profile-form" onSubmit={handleSubmit}>
      <div className="profile-form__header">
        <p className="profile-form__eyebrow">Profile details</p>
        <h2 className="profile-form__title">
          {isNew ? "Create your profile" : "Profile info"}
        </h2>
        <p className="profile-form__description">
          {isNew
            ? "Add a short introduction about yourself and save when you are ready."
            : "Introduce yourself so other users can understand your travel style better."}
        </p>
      </div>

      <div className="profile-form__field">
        <label className="profile-form__label" htmlFor="aboutMe">
          About me
        </label>

        <textarea
          id="aboutMe"
          name="aboutMe"
          className="profile-form__textarea"
          placeholder="Tell something about yourself, your travel habits and preferences..."
          value={aboutMe}
          onChange={(e) => setAboutMe(e.target.value)}
          rows={6}
        />
      </div>

      <div className="profile-form__actions">
        <Button type="submit" disabled={isSaving}>
          {isSaving
            ? "Saving..."
            : isNew
              ? "Create profile"
              : "Save profile"}
        </Button>
      </div>

      {message && (
        <p
          className={`profile-form__message ${
            message.toLowerCase().includes("failed")
              ? "profile-form__message--error"
              : "profile-form__message--success"
          }`}
        >
          {message}
        </p>
      )}
    </form>
  );
}
