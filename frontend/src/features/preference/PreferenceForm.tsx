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

type ArrayPreferenceKey = "genders" | "roles";

const genders: Gender[] = ["Male", "Female", "Other"];
const roles: Role[] = ["Driver", "Passenger", "Both"];

export default function PreferenceForm({ preference, onSave }: Props) {
  const [form, setForm] = useState<CreatePreferenceRequest>({
    genders: [],
    roles: [],
    radius: 10,
  });

  const [isSaving, setIsSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!preference) return;

    setForm({
      genders: preference.genders,
      roles: preference.roles,
      radius: preference.radius,
    });
  }, [preference]);

  function toggleArrayValue<T extends string>(
    key: ArrayPreferenceKey,
    value: T
  ) {
    setForm((prev: CreatePreferenceRequest) => {
      const current = prev[key] as T[];
      const exists = current.includes(value);

      return {
        ...prev,
        [key]: exists
          ? current.filter((item) => item !== value)
          : [...current, value],
      };
    });
  }

  function handleNumberChange(e: React.ChangeEvent<HTMLInputElement>) {
    const { name, value } = e.target;

    setForm((prev: CreatePreferenceRequest) => ({
      ...prev,
      [name]: Number(value),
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
              onChange={() => toggleArrayValue("genders", g)}
            />
            {g}
          </label>
        ))}
      </div>

      <div>
        <h3>Preferred roles</h3>
        {roles.map((r) => (
          <label key={r} style={{ display: "block" }}>
            <input
              type="checkbox"
              checked={form.roles.includes(r)}
              onChange={() => toggleArrayValue("roles", r)}
            />
            {r}
          </label>
        ))}
      </div>

      <div>
        <label>Maximum radius</label>
        <input
          name="radius"
          type="number"
          min={1}
          value={form.radius}
          onChange={handleNumberChange}
        />
      </div>

      <button type="submit" disabled={isSaving}>
        {isSaving ? "Saving..." : "Save Preference"}
      </button>

      {message && <p>{message}</p>}
    </form>
  );
}