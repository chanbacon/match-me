import "./PreferenceForm.css";
import { useEffect, useState } from "react";
import type { Gender, Role } from "../../shared/types/bio";
import type {
  PreferenceData,
  CreatePreferenceRequest,
} from "../../shared/types/preference";
import Button from "../../shared/ui/Button";

type Props = {
  preference: PreferenceData | null;
  onSave: (data: CreatePreferenceRequest) => Promise<void>;
};

const genders: Gender[] = ["Male", "Female", "Other"];
const roles: Role[] = ["Driver", "Passenger", "Both"];

function clamp(value: number, min: number, max: number) {
  return Math.min(Math.max(value, min), max);
}

export default function PreferenceForm({ preference, onSave }: Props) {
  const [form, setForm] = useState<CreatePreferenceRequest>({
    genders: [],
    role: "Both",
    radius: 0,
    talkativeLevel: 3,
  });

  const [isSaving, setIsSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!preference) return;

    setForm({
      genders: preference.genders,
      role: preference.role,
      radius: clamp(preference.radius, 0, 5),
      talkativeLevel: clamp(preference.talkativeLevel, 0, 7),
    });
  }, [preference]);

  function toggleGender(value: Gender) {
    setForm((prev) => {
      const exists = prev.genders.includes(value);
      return {
        ...prev,
        genders: exists
          ? prev.genders.filter((g) => g !== value)
          : [...prev.genders, value],
      };
    });
  }

  function handleNumberChange(e: React.ChangeEvent<HTMLInputElement>) {
    const { name, value } = e.target;

    if (value === "") {
      return;
    }

    let numericValue = parseInt(value, 10);

    if (Number.isNaN(numericValue)) {
      return;
    }

    if (name === "radius") {
      numericValue = clamp(numericValue, 0, 5);
    }

    if (name === "talkativeLevel") {
      numericValue = clamp(numericValue, 0, 7);
    }

    setForm((prev) => ({
      ...prev,
      [name]: numericValue,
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
    <form className="preference-form" onSubmit={handleSubmit}>
      <div className="preference-form__header">
        <p className="preference-form__eyebrow">Matching settings</p>
        <h2 className="preference-form__title">Preference</h2>
        <p className="preference-form__description">
          Choose who you would like to match with and how far you are willing
          to travel.
        </p>
      </div>

      <div className="preference-form__grid">
        <section className="preference-form__section">
          <div className="preference-form__section-header">
            <h3 className="preference-form__section-title">Preferred genders</h3>
            <p className="preference-form__section-description">
              Select one or more gender preferences.
            </p>
          </div>

          <div className="preference-form__options">
            {genders.map((g) => {
              const checked = form.genders.includes(g);

              return (
                <label
                  key={g}
                  className={`preference-form__option ${
                    checked ? "preference-form__option--active" : ""
                  }`}
                >
                  <input
                    className="preference-form__checkbox"
                    type="checkbox"
                    checked={checked}
                    onChange={() => toggleGender(g)}
                  />
                  <span className="preference-form__option-text">{g}</span>
                </label>
              );
            })}
          </div>
        </section>

        <section className="preference-form__section">
          <div className="preference-form__section-header">
            <h3 className="preference-form__section-title">Preferred role</h3>
            <p className="preference-form__section-description">
              Choose which ride role fits your preference best.
            </p>
          </div>

          <select
            className="preference-form__input"
            value={form.role}
            onChange={(e) =>
              setForm((prev) => ({
                ...prev,
                role: e.target.value as Role,
              }))
            }
          >
            {roles.map((r) => (
              <option key={r} value={r}>
                {r}
              </option>
            ))}
          </select>
        </section>

        <section className="preference-form__section">
          <div className="preference-form__section-header">
            <h3 className="preference-form__section-title">Maximum radius</h3>
            <p className="preference-form__section-description">
              Set the maximum distance for your match recommendations.
            </p>
          </div>

          <div className="preference-form__radius-wrap">
            <label className="preference-form__label" htmlFor="radius">
              Radius in kilometers
            </label>
            <input
              id="radius"
              className="preference-form__input"
              name="radius"
              type="number"
              min={0}
              max={5}
              step={1}
              value={form.radius}
              onChange={handleNumberChange}
            />
          </div>
        </section>

        <section className="preference-form__section">
          <div className="preference-form__section-header">
            <h3 className="preference-form__section-title">
              Talkative level (0–7)
            </h3>
            <p className="preference-form__section-description">
              Choose how talkative you would prefer your match to be.
            </p>
          </div>

          <div className="preference-form__radius-wrap">
            <label
              className="preference-form__label"
              htmlFor="talkativeLevel"
            >
              Preferred talkative level
            </label>
            <input
              id="talkativeLevel"
              className="preference-form__input"
              name="talkativeLevel"
              type="number"
              min={0}
              max={7}
              step={1}
              value={form.talkativeLevel}
              onChange={handleNumberChange}
            />
          </div>
        </section>
      </div>

      <div className="preference-form__actions">
        <Button type="submit" disabled={isSaving}>
          {isSaving ? "Saving..." : "Save preference"}
        </Button>
      </div>

      {message && (
        <p
          className={`preference-form__message ${
            message.toLowerCase().includes("failed")
              ? "preference-form__message--error"
              : "preference-form__message--success"
          }`}
        >
          {message}
        </p>
      )}
    </form>
  );
}