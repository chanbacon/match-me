import "./PreferenceForm.css";
import { useEffect, useState } from "react";
import type { Gender, Role } from "../../shared/types/bio";
import type {
  PreferenceData,
  CreatePreferenceRequest,
} from "../../shared/types/preference";
import Button from "../../shared/ui/Button";
import "./PreferenceForm.css";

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
                    onChange={() => toggleArrayValue("genders", g)}
                  />
                  <span className="preference-form__option-text">{g}</span>
                </label>
              );
            })}
          </div>
        </section>

        <section className="preference-form__section">
          <div className="preference-form__section-header">
            <h3 className="preference-form__section-title">Preferred roles</h3>
            <p className="preference-form__section-description">
              Choose which ride roles fit your preference.
            </p>
          </div>

          <div className="preference-form__options">
            {roles.map((r) => {
              const checked = form.roles.includes(r);

              return (
                <label
                  key={r}
                  className={`preference-form__option ${
                    checked ? "preference-form__option--active" : ""
                  }`}
                >
                  <input
                    className="preference-form__checkbox"
                    type="checkbox"
                    checked={checked}
                    onChange={() => toggleArrayValue("roles", r)}
                  />
                  <span className="preference-form__option-text">{r}</span>
                </label>
              );
            })}
          </div>
        </section>

        <section className="preference-form__section preference-form__section--full">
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
              min={1}
              value={form.radius}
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