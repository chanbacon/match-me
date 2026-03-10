import { useState } from "react";
import type { ProfileData } from "../../../shared/types/user";

type ProfileFormProps = {
  profile: ProfileData;
  onSave: (data: ProfileData) => void;
};

export default function ProfileForm({ profile, onSave }: ProfileFormProps) {
  const [form, setForm] = useState<ProfileData>(profile);

  function handleChange(
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) {
    setForm({
      ...form,
      [e.target.name]: e.target.value,
    });
  }

  function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    onSave(form);
  }

  return (
    <form onSubmit={handleSubmit}>
      <h2>Profile Info</h2>

      <input
        name="name"
        placeholder="Name"
        value={form.name || ""}
        onChange={handleChange}
      />

      <textarea
        name="aboutMe"
        placeholder="About me"
        value={form.aboutMe || ""}
        onChange={handleChange}
      />

      <input
        name="city"
        placeholder="City"
        value={form.city || ""}
        onChange={handleChange}
      />

      <h2>Bio</h2>

      <input
        name="gender"
        placeholder="Gender"
        value={form.gender || ""}
        onChange={handleChange}
      />

      <input
        name="interests"
        placeholder="Interests"
        value={form.interests || ""}
        onChange={handleChange}
      />

      <input
        name="musicGenre"
        placeholder="Music genre"
        value={form.musicGenre || ""}
        onChange={handleChange}
      />

      <input
        name="talkativeLevel"
        placeholder="Talkative level (1-5)"
        value={form.talkativeLevel || ""}
        onChange={handleChange}
      />

      <input
        name="travelPattern"
        placeholder="Travel pattern"
        value={form.travelPattern || ""}
        onChange={handleChange}
      />

      <h2>Preferences</h2>

      <input
        name="preferredGender"
        placeholder="Preferred gender"
        value={form.preferredGender || ""}
        onChange={handleChange}
      />

      <input
        name="preferredRoles"
        placeholder="Connection type"
        value={form.preferredRoles || ""}
        onChange={handleChange}
      />

      <input
        name="radius"
        placeholder="Max distance (km)"
        value={form.radius || ""}
        onChange={handleChange}
      />

      <button type="submit">Save Profile</button>
    </form>
  );
}