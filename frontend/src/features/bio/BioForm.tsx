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
  latitude: string;
  longitude: string;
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
    latitude: "",
    longitude: "",
    cities: [],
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
      cities: bio.cities,
    });

    if (bio.cities.length > 0) {
      const matchingCity = cities.find((city) => city.name === bio.cities[0]);
      setSelectedCityId(matchingCity?.id ?? "");
    }
  }, [bio, cities]);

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
    const values = Array.from(e.target.selectedOptions, (option) => option.value as T);

    setForm((prev) => ({
      ...prev,
      [field]: values,
    }));
  }

  function handleCityChange(e: React.ChangeEvent<HTMLSelectElement>) {
    const cityId = e.target.value;
    setSelectedCityId(cityId);

    const selectedCity = cities.find((city) => city.id === cityId);

    if (!selectedCity) {
      setForm((prev) => ({
        ...prev,
        cities: [],
        latitude: "",
        longitude: "",
      }));
      return;
    }

    setForm((prev) => ({
      ...prev,
      cities: [selectedCity.name],
      latitude: selectedCity.latitude,
      longitude: selectedCity.longitude,
    }));
  }

  function handleUseCurrentLocation() {
    if (!navigator.geolocation) {
      setMessage("Geolocation is not supported by your browser.");
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (position) => {
        setSelectedCityId("");
        setForm((prev) => ({
          ...prev,
          latitude: String(position.coords.latitude),
          longitude: String(position.coords.longitude),
          cities: [],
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
      await onSave(form);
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
        <label>Music Genres</label>
        <select
          multiple
          value={form.musicGenres}
          onChange={(e) => handleMultiSelectChange<MusicGenre>(e, "musicGenres")}
        >
          {musicGenres.map((genre) => (
            <option key={genre} value={genre}>
              {genre}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Travel Patterns</label>
        <select
          multiple
          value={form.travelPatterns}
          onChange={(e) => handleMultiSelectChange<TravelPattern>(e, "travelPatterns")}
        >
          {travelPatterns.map((pattern) => (
            <option key={pattern} value={pattern}>
              {pattern}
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
        <label>City</label>
        <select value={selectedCityId} onChange={handleCityChange}>
          <option value="">Select a city</option>
          {cities.map((city) => (
            <option key={city.id} value={city.id}>
              {city.name}
            </option>
          ))}
        </select>
      </div>

      <div>
        <button type="button" onClick={handleUseCurrentLocation}>
          Use current location
        </button>
      </div>

      <div>
        <label>Latitude</label>
        <input type="text" value={form.latitude} readOnly />
      </div>

      <div>
        <label>Longitude</label>
        <input type="text" value={form.longitude} readOnly />
      </div>

      <button type="submit" disabled={isSaving}>
        {isSaving ? "Saving..." : "Save Bio"}
      </button>

      {message && <p>{message}</p>}
    </form>
  );
}