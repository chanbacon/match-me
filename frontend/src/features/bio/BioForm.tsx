import { useEffect, useState } from "react";
import type {
  BioData,
  CreateBioRequest,
  Gender,
  Role,
  MusicGenre,
  TravelPattern,
} from "../../shared/types/bio";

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
    musicGenre: "Rock",
    travelPattern: "Daily",
    talkativeLevel: 0,
    latitude: "",
    longitude: "",
    cities: [],
  });

  const [citiesInput, setCitiesInput] = useState("");
  const [isSaving, setIsSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!bio) return;

    setForm({
      gender: bio.gender,
      role: bio.role,
      musicGenre: bio.musicGenre,
      travelPattern: bio.travelPattern,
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
      [name]: name === "talkativeLevel" ? Number(value) : value,
    }));
  }

  async function handleUseCurrentLocation() {
    if (!navigator.geolocation) {
      setMessage("Geolocation is not supported by your browser.");
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (position) => {
        setForm((prev) => ({
          ...prev,
          latitude: String(position.coords.latitude),
          longitude: String(position.coords.longitude),
        }));
        setMessage("Location updated.");
      },
      () => {
        setMessage("Could not get your location.");
      }
    );
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setMessage(null);

    try {
      setIsSaving(true);

      await onSave({
        ...form,
        cities: citiesInput
          .split(",")
          .map((c) => c.trim())
          .filter(Boolean),
      });

      setMessage("Bio saved successfully.");
    } catch (error) {
      console.error(error);
      setMessage("Failed to save bio.");
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      <h2>Bio</h2>

      <div>
        <label>Gender</label>
        <select name="gender" value={form.gender} onChange={handleChange}>
          {genders.map((g) => (
            <option key={g} value={g}>
              {g}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Role</label>
        <select name="role" value={form.role} onChange={handleChange}>
          {roles.map((r) => (
            <option key={r} value={r}>
              {r}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Music Genre</label>
        <select
          name="musicGenre"
          value={form.musicGenre}
          onChange={handleChange}
        >
          {musicGenres.map((g) => (
            <option key={g} value={g}>
              {g}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Travel Pattern</label>
        <select
          name="travelPattern"
          value={form.travelPattern}
          onChange={handleChange}
        >
          {travelPatterns.map((t) => (
            <option key={t} value={t}>
              {t}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Talkative Level (0–7)</label>
        <input
          name="talkativeLevel"
          type="number"
          min={0}
          max={7}
          value={form.talkativeLevel}
          onChange={handleChange}
        />
      </div>

      <div>
        <label>Latitude</label>
        <input
          name="latitude"
          type="text"
          value={form.latitude}
          onChange={handleChange}
        />
      </div>

      <div>
        <label>Longitude</label>
        <input
          name="longitude"
          type="text"
          value={form.longitude}
          onChange={handleChange}
        />
      </div>

      <div>
        <button type="button" onClick={handleUseCurrentLocation}>
          Use current location
        </button>
      </div>

      <div>
        <label>Cities (comma separated)</label>
        <input
          placeholder="Tallinn, Tartu"
          value={citiesInput}
          onChange={(e) => setCitiesInput(e.target.value)}
        />
      </div>

      <button type="submit" disabled={isSaving}>
        {isSaving ? "Saving..." : "Save Bio"}
      </button>

      {message && <p>{message}</p>}
    </form>
  );
}