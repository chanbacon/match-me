import { useEffect, useState } from "react";
import type {
  Gender,
  Role,
  MusicGenre,
  TravelPattern,
} from "../../shared/types/bio";
import type {
  PreferenceData,
  CreatePreferenceRequest,
} from "../../shared/types/preference";

type Props = {
  preference: PreferenceData | null;
  onSave: (data: CreatePreferenceRequest) => Promise<void>;
};

type ArrayPreferenceKey =
  | "genders"
  | "roles"
  | "travelPatterns"
  | "musicGenres";

const genders: Gender[] = ["Male", "Female", "Other"];
const roles: Role[] = ["Driver", "Passenger", "Both"];
const musicGenres: MusicGenre[] = [
  "Rock",
  "Metal",
  "Pop",
  "Jazz",
  "Rap",
  "Classical",
];
const travelPatterns: TravelPattern[] = [
  "Daily",
  "Hybrid",
  "Weekend",
  "Flexible",
  "EventBased",
];

export default function PreferenceForm({ preference, onSave }: Props) {
  const [form, setForm] = useState<CreatePreferenceRequest>({
    genders: [],
    roles: [],
    radius: 10,
    travelPatterns: [],
    musicGenres: [],
    talkativeLevel: 0,
  });

  const [isSaving, setIsSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!preference) return;
    setForm({
      genders: preference.genders,
      roles: preference.roles,
      radius: preference.radius,
      travelPatterns: preference.travelPatterns,
      musicGenres: preference.musicGenres,
      talkativeLevel: preference.talkativeLevel,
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
      setMessage("Preference backend is probably not ready yet.");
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
        <h3>Preferred music genres</h3>
        {musicGenres.map((g) => (
          <label key={g} style={{ display: "block" }}>
            <input
              type="checkbox"
              checked={form.musicGenres.includes(g)}
              onChange={() => toggleArrayValue("musicGenres", g)}
            />
            {g}
          </label>
        ))}
      </div>

      <div>
        <h3>Preferred travel patterns</h3>
        {travelPatterns.map((t) => (
          <label key={t} style={{ display: "block" }}>
            <input
              type="checkbox"
              checked={form.travelPatterns.includes(t)}
              onChange={() => toggleArrayValue("travelPatterns", t)}
            />
            {t}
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

      <div>
        <label>Preferred talkative level</label>
        <input
          name="talkativeLevel"
          type="number"
          min={0}
          max={7}
          value={form.talkativeLevel}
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