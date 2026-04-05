import "./BioForm.css";
import { useEffect, useState } from "react";
import Button from "../../shared/ui/Button";
import type {
  BioData,
  CreateBioRequest,
  Gender,
  Role,
  MusicGenre,
  TravelPattern,
} from "../../shared/types/bio";
import "./BioForm.css";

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
      () => setMessage("Could not get location.")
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
    <form className="bio-form" onSubmit={handleSubmit}>
      <div className="bio-form__header">
        <p className="bio-form__eyebrow">Personal details</p>
        <h2 className="bio-form__title">Bio</h2>
        <p className="bio-form__description">
          Add your basic information and travel habits so others can get a
          better idea of who you are.
        </p>
      </div>

      <div className="bio-form__grid">
        <div className="bio-form__field">
          <label className="bio-form__label" htmlFor="gender">
            Gender
          </label>
          <select
            id="gender"
            className="bio-form__select"
            name="gender"
            value={form.gender}
            onChange={handleChange}
          >
            {genders.map((g) => (
              <option key={g} value={g}>
                {g}
              </option>
            ))}
          </select>
        </div>

        <div className="bio-form__field">
          <label className="bio-form__label" htmlFor="role">
            Role
          </label>
          <select
            id="role"
            className="bio-form__select"
            name="role"
            value={form.role}
            onChange={handleChange}
          >
            {roles.map((r) => (
              <option key={r} value={r}>
                {r}
              </option>
            ))}
          </select>
        </div>

        <div className="bio-form__field">
          <label className="bio-form__label" htmlFor="talkativeLevel">
            Talkative level
          </label>
          <input
            id="talkativeLevel"
            className="bio-form__input"
            type="number"
            name="talkativeLevel"
            value={form.talkativeLevel}
            min={0}
            max={7}
            onChange={handleChange}
          />
        </div>

        <div className="bio-form__field bio-form__field--full">
          <label className="bio-form__label" htmlFor="musicGenres">
            Music genres
          </label>
          <select
            id="musicGenres"
            className="bio-form__select bio-form__select--multi"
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
          <p className="bio-form__hint">
            Hold Ctrl or Cmd to select multiple options.
          </p>
        </div>

        <div className="bio-form__field bio-form__field--full">
          <label className="bio-form__label" htmlFor="travelPatterns">
            Travel patterns
          </label>
          <select
            id="travelPatterns"
            className="bio-form__select bio-form__select--multi"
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
          <p className="bio-form__hint">
            Choose the travel styles that describe you best.
          </p>
        </div>
      </div>

      <section className="bio-form__section">
        <div className="bio-form__section-header">
          <h3 className="bio-form__section-title">Current location</h3>
          <p className="bio-form__section-description">
            Pick a city or use your current device location.
          </p>
        </div>

        <div className="bio-form__location-row">
          <div className="bio-form__field bio-form__field--grow">
            <label className="bio-form__label" htmlFor="currentCity">
              Current city
            </label>
            <select
              id="currentCity"
              className="bio-form__select"
              value={selectedCityId}
              onChange={handleCityChange}
            >
              <option value="">Select city</option>
              {cities.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </div>

          <div className="bio-form__location-action">
            <label className="bio-form__label bio-form__label--hidden">
              Use location
            </label>
            <Button
              type="button"
              variant="secondary"
              onClick={handleUseCurrentLocation}
            >
              Use current location
            </Button>
          </div>
        </div>

        <div className="bio-form__coordinates">
          <div className="bio-form__coordinate-card">
            <span className="bio-form__coordinate-label">Latitude</span>
            <strong className="bio-form__coordinate-value">
              {form.latitude}
            </strong>
          </div>

          <div className="bio-form__coordinate-card">
            <span className="bio-form__coordinate-label">Longitude</span>
            <strong className="bio-form__coordinate-value">
              {form.longitude}
            </strong>
          </div>
        </div>
      </section>

      <section className="bio-form__section">
        <div className="bio-form__section-header">
          <h3 className="bio-form__section-title">Frequent travel destinations</h3>
          <p className="bio-form__section-description">
            Select the places you often travel to.
          </p>
        </div>

        <div className="bio-form__field">
          <label className="bio-form__label" htmlFor="frequentDestinations">
            Destinations
          </label>
          <select
            id="frequentDestinations"
            className="bio-form__select bio-form__select--multi"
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
          <p className="bio-form__hint">
            You can choose multiple destinations from the list.
          </p>
        </div>
      </section>

      <div className="bio-form__actions">
        <Button type="submit" disabled={isSaving}>
          {isSaving ? "Saving..." : "Save bio"}
        </Button>
      </div>

      {message && (
        <p
          className={`bio-form__message ${
            message.toLowerCase().includes("failed") ||
            message.toLowerCase().includes("could not")
              ? "bio-form__message--error"
              : "bio-form__message--success"
          }`}
        >
          {message}
        </p>
      )}
    </form>
  );
}