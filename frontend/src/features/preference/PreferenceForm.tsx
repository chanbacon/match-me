import { useEffect, useState } from "react";
import type { Gender, Role } from "../../shared/types/bio";
import type {
  PreferenceData,
  CreatePreferenceRequest,
} from "../../shared/types/preference";

type Props = {
  preference: PreferenceData | null;
  onSave: (data: CreatePreferenceRequest) => Promise<void>;
};

const genders: Gender[] = ["Male", "Female", "Other"];
const roles: Role[] = ["Driver", "Passenger", "Both"];

export default function PreferenceForm({ preference, onSave }: Props) {
  const [form, setForm] = useState<CreatePreferenceRequest>({
    genders: [],
    role: "Both",
    radius: 10,
  });

  const [isSaving, setIsSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!preference) return;

    setForm({
      genders: preference.genders,
      role: preference.role,
      radius: preference.radius,
    });
  }, [preference]);

  function toggleGender(value: Gender) {
    setForm((prev) => {
      const exists = prev.genders.includes(value);

      return {
        ...prev,
        genders: exists
          ? prev.genders.filter((item) => item !== value)
          : [...prev.genders, value],
      };
    });
  }

  function handleRoleChange(e: React.ChangeEvent<HTMLSelectElement>) {
    const value = e.target.value as Role;

    setForm((prev) => ({
      ...prev,
      role: value,
    }));
  }

  function handleRadiusChange(e: React.ChangeEvent<HTMLInputElement>) {
    const value = Number(e.target.value);

    setForm((prev) => ({
      ...prev,
      radius: value,
    }));
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setMessage(null);

    try {
      setIsSaving(true);
      await onSave(form);
      setMessage("Preference saved successfully.");
    } catch (error) {
      console.error(error);
      setMessage("Failed to save preference.");
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      <h2>Preference</h2>

      <div>
        <h3>Preferred genders</h3>
        {genders.map((g) => (
          <label key={g} style={{ display: "block" }}>
            <input
              type="checkbox"
              checked={form.genders.includes(g)}
              onChange={() => toggleGender(g)}
            />
            {g}
          </label>
        ))}
      </div>

      <div>
        <h3>Preferred role</h3>
        <select value={form.role} onChange={handleRoleChange}>
          {roles.map((r) => (
            <option key={r} value={r}>
              {r}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Maximum radius</label>
        <input
          name="radius"
          type="number"
          min={1}
          value={form.radius}
          onChange={handleRadiusChange}
        />
      </div>

      <button type="submit" disabled={isSaving}>
        {isSaving ? "Saving..." : "Save Preference"}
      </button>

      {message && <p>{message}</p>}
    </form>
  );
}