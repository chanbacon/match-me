import { useEffect, useState } from "react";
import type {
  BioData,
  CreateBioRequest,
  Gender,
  Role,
  MusicGenre,
  TravelPattern,
} from "../../shared/types/bio";

type CityOption = {
  id: string;
  name: string;
  latitude: number;
  longitude: number;
};

type Props = {
  bio: BioData | null;
  cities: CityOption[];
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

export default function BioForm({ bio, cities, onSave }: Props) {
  const [form, setForm] = useState<CreateBioRequest>({
    gender: "Other",
    role: "Both",
    musicGenres: ["Rock"],
    travelPatterns: ["Daily"],
    talkativeLevel: 0,
    latitude: 0,
    longitude: 0,
    frequentDestinations: [],
  });

  const [selectedCityId, setSelectedCityId] = useState("");
  const [isSaving, setIsSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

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
      frequentDestinations: bio.frequentDestinations,
    });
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

  function handleMultiSelectChange<T extends string>(
    e: React.ChangeEvent<HTMLSelectElement>,
    field: "musicGenres" | "travelPatterns"
  ) {
    const values = Array.from(
      e.target.selectedOptions,
      (option) => option.value as T
    );

    setForm((prev) => ({
      ...prev,
      [field]: values,
    }));
  }

  function handleCityChange(e: React.ChangeEvent<HTMLSelectElement>) {
    const cityId = e.target.value;
    setSelectedCityId(cityId);

    const selectedCity = cities.find((c) => c.id === cityId);

    if (!selectedCity) {
      setForm((prev) => ({
        ...prev,
        latitude: 0,
        longitude: 0,
      }));
      return;
    }

    setForm((prev) => ({
      ...prev,
      latitude: selectedCity.latitude,
      longitude: selectedCity.longitude,
    }));
  }

  function handleUseCurrentLocation() {
    if (!navigator.geolocation) {
      setMessage("Geolocation is not supported.");
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setSelectedCityId("");
        setForm((prev) => ({
          ...prev,
          latitude: pos.coords.latitude,
          longitude: pos.coords.longitude,
        }));
        setMessage("Location updated.");
      },
      () => setMessage("Could not get location")
    );
  }

  function handleFrequentDestinationsChange(
    e: React.ChangeEvent<HTMLSelectElement>
  ) {
    const values = Array.from(
      e.target.selectedOptions,
      (option) => option.value
    );

    setForm((prev) => ({
      ...prev,
      frequentDestinations: values,
    }));
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setMessage(null);

    try {
      setIsSaving(true);
      await onSave(form);
      setMessage("Bio saved successfully.");
    } catch (err) {
      console.error(err);
      setMessage("Failed to save bio.");
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      <h2>Bio</h2>

      <label>Gender</label>
      <select name="gender" value={form.gender} onChange={handleChange}>
        {genders.map((g) => (
          <option key={g} value={g}>
            {g}
          </option>
        ))}
      </select>

      <label>Role</label>
      <select name="role" value={form.role} onChange={handleChange}>
        {roles.map((r) => (
          <option key={r} value={r}>
            {r}
          </option>
        ))}
      </select>

      <label>Music Genres</label>
      <select
        multiple
        value={form.musicGenres}
        onChange={(e) =>
          handleMultiSelectChange<MusicGenre>(e, "musicGenres")
        }
      >
        {musicGenres.map((g) => (
          <option key={g} value={g}>
            {g}
          </option>
        ))}
      </select>

      <label>Travel Patterns</label>
      <select
        multiple
        value={form.travelPatterns}
        onChange={(e) =>
          handleMultiSelectChange<TravelPattern>(e, "travelPatterns")
        }
      >
        {travelPatterns.map((t) => (
          <option key={t} value={t}>
            {t}
          </option>
        ))}
      </select>

      <label>Talkative Level</label>
      <input
        type="number"
        name="talkativeLevel"
        value={form.talkativeLevel}
        min={0}
        max={7}
        onChange={handleChange}
      />

      <div>
        <h3>Current Location</h3>

        <label>Current City</label>
        <select value={selectedCityId} onChange={handleCityChange}>
          <option value="">Select city</option>
          {cities.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>

        <button type="button" onClick={handleUseCurrentLocation}>
          Use current location
        </button>

        <p>Latitude: {form.latitude}</p>
        <p>Longitude: {form.longitude}</p>
      </div>

      <hr />

      <div>
        <h3>Frequent Travel Destinations</h3>

        <select
          multiple
          value={form.frequentDestinations}
          onChange={handleFrequentDestinationsChange}
        >
          {cities.map((c) => (
            <option key={c.id} value={c.name}>
              {c.name}
            </option>
          ))}
        </select>
      </div>

      <button disabled={isSaving}>
        {isSaving ? "Saving..." : "Save Bio"}
      </button>

      {message && <p>{message}</p>}
    </form>
  );
}