import { useEffect, useState } from "react";
import type {
  BioData,
  CreateBioRequest,
  Gender,
  Role,
  MusicGenre,
  TravelPattern,
} from "../../../shared/types/bio";

type Props = {
  bio: BioData | null;
  onSave: (data: CreateBioRequest) => Promise<void>;
};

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

export default function BioForm({ bio, onSave }: Props) {
  const [form, setForm] = useState<CreateBioRequest>({
    gender: "Other",
    role: "Both",
    musicGenres: [],
    travelPatterns: [],
    talkativeLevel: 0,
    latitude: 0,
    longitude: 0,
    cities: [],
  });

  const [citiesInput, setCitiesInput] = useState("");

  useEffect(() => {
    if (!bio) return;

    setForm({
      gender: bio.gender,
      role: bio.role,
      musicGenres: bio.musicGenres,
      travelPatterns: bio.travelPatterns,
      talkativeLevel: bio.talkativeLevel,
      latitude: bio.latitude,
      longitude: bio.longitude,
      cities: bio.cities,
    });

    setCitiesInput(bio.cities.join(", "));
  }, [bio]);

  function handleChange(
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) {
    const { name, value } = e.target;

    setForm((prev) => ({
      ...prev,
      [name]:
        name === "talkativeLevel" ||
        name === "latitude" ||
        name === "longitude"
          ? Number(value)
          : value,
    }));
  }

  function toggleMusicGenre(value: MusicGenre) {
    setForm((prev) => {
      const exists = prev.musicGenres.includes(value);

      return {
        ...prev,
        musicGenres: exists
          ? prev.musicGenres.filter((item) => item !== value)
          : [...prev.musicGenres, value],
      };
    });
  }

  function toggleTravelPattern(value: TravelPattern) {
    setForm((prev) => {
      const exists = prev.travelPatterns.includes(value);

      return {
        ...prev,
        travelPatterns: exists
          ? prev.travelPatterns.filter((item) => item !== value)
          : [...prev.travelPatterns, value],
      };
    });
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();

    await onSave({
      ...form,
      cities: citiesInput
        .split(",")
        .map((c) => c.trim())
        .filter(Boolean),
    });
  }

  return (
    <form onSubmit={handleSubmit}>
      <h2>Bio</h2>

      <select name="gender" value={form.gender} onChange={handleChange}>
        {genders.map((g) => (
          <option key={g} value={g}>
            {g}
          </option>
        ))}
      </select>

      <select name="role" value={form.role} onChange={handleChange}>
        {roles.map((r) => (
          <option key={r} value={r}>
            {r}
          </option>
        ))}
      </select>

      <h3>Music Genres</h3>
      {musicGenres.map((g) => (
        <label key={g}>
          <input
            type="checkbox"
            checked={form.musicGenres.includes(g)}
            onChange={() => toggleMusicGenre(g)}
          />
          {g}
        </label>
      ))}

      <h3>Travel Patterns</h3>
      {travelPatterns.map((t) => (
        <label key={t}>
          <input
            type="checkbox"
            checked={form.travelPatterns.includes(t)}
            onChange={() => toggleTravelPattern(t)}
          />
          {t}
        </label>
      ))}

      <input
        name="talkativeLevel"
        type="number"
        min={0}
        max={7}
        value={form.talkativeLevel}
        onChange={handleChange}
      />

      <input
        name="latitude"
        type="number"
        step="0.000001"
        value={form.latitude}
        onChange={handleChange}
      />

      <input
        name="longitude"
        type="number"
        step="0.000001"
        value={form.longitude}
        onChange={handleChange}
      />

      <input
        placeholder="Cities (comma separated)"
        value={citiesInput}
        onChange={(e) => setCitiesInput(e.target.value)}
      />

      <button type="submit">Save Bio</button>
    </form>
  );
}