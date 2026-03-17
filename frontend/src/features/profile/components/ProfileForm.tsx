import { useEffect, useState } from "react";
import type { ProfileData } from "../../../shared/types/user";

type Props = {
  profile: ProfileData;
  onSave: (data: ProfileData) => Promise<void>;
};

export default function ProfileForm({ profile, onSave }: Props) {
  const [form, setForm] = useState<ProfileData>(profile);

  useEffect(() => {
    setForm(profile);
  }, [profile]);

  function handleChange(
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) {
    const { name, value } = e.target;

    setForm((prev) => ({
      ...prev,
      [name]: value,
    }));
  }

  async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    await onSave(form);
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

      <button type="submit">Save Profile</button>
    </form>
  );
}